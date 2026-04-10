"""
KisanSathi — Federated Learning Simulation
===========================================
Demonstrates privacy-preserving on-device model improvement using
Federated Averaging (FedAvg) across 3 simulated farmer "devices".

Device A : Grain crops (Apple, Corn, Grape)
Device B : Tomato diseases (Tomato, Strawberry, Pepper)
Device C : Root/Potato crops (Potato, Squash, Soybean, Citrus)

Usage
-----
    pip install torch torchvision matplotlib pillow
    python federated_sim.py --data_dir /path/to/PlantVillage --rounds 3

If --data_dir is not provided, synthetic random data is used so the
script runs without any dataset (useful for demo / CI).
"""

import argparse
import copy
import os
import random
import time
from pathlib import Path

import numpy as np
import matplotlib
matplotlib.use("Agg")          # headless — works on servers with no display
import matplotlib.pyplot as plt
import matplotlib.patches as mpatches

import torch
import torch.nn as nn
import torch.optim as optim
from torch.utils.data import DataLoader, Dataset, Subset
from torchvision import models, transforms

# ── Config ────────────────────────────────────────────────────────────────────

NUM_CLASSES   = 38
INPUT_SIZE    = 224
LOCAL_EPOCHS  = 3
BATCH_SIZE    = 16
LEARNING_RATE = 1e-4
NUM_ROUNDS    = 3
DEVICE        = "cuda" if torch.cuda.is_available() else "cpu"

# PlantVillage class groupings per simulated device
DEVICE_GROUPS = {
    "Device A (Grain/Fruit)": [
        "Apple___Apple_scab", "Apple___Black_rot", "Apple___Cedar_apple_rust", "Apple___healthy",
        "Blueberry___healthy", "Cherry_(including_sour)___Powdery_mildew", "Cherry_(including_sour)___healthy",
        "Corn_(maize)___Cercospora_leaf_spot Gray_leaf_spot", "Corn_(maize)___Common_rust_",
        "Corn_(maize)___Northern_Leaf_Blight", "Corn_(maize)___healthy",
        "Grape___Black_rot", "Grape___Esca_(Black_Measles)", "Grape___Leaf_blight_(Isariopsis_Leaf_Spot)",
        "Grape___healthy",
    ],
    "Device B (Tomato/Pepper)": [
        "Tomato___Bacterial_spot", "Tomato___Early_blight", "Tomato___Late_blight",
        "Tomato___Leaf_Mold", "Tomato___Septoria_leaf_spot",
        "Tomato___Spider_mites Two-spotted_spider_mite", "Tomato___Target_Spot",
        "Tomato___Tomato_Yellow_Leaf_Curl_Virus", "Tomato___Tomato_mosaic_virus", "Tomato___healthy",
        "Pepper,_bell___Bacterial_spot", "Pepper,_bell___healthy",
        "Strawberry___Leaf_scorch", "Strawberry___healthy",
    ],
    "Device C (Root/Citrus)": [
        "Potato___Early_blight", "Potato___Late_blight", "Potato___healthy",
        "Orange___Haunglongbing_(Citrus_greening)", "Peach___Bacterial_spot", "Peach___healthy",
        "Raspberry___healthy", "Soybean___healthy", "Squash___Powdery_mildew",
    ],
}

ALL_LABELS = [
    "Apple___Apple_scab", "Apple___Black_rot", "Apple___Cedar_apple_rust", "Apple___healthy",
    "Blueberry___healthy", "Cherry_(including_sour)___Powdery_mildew", "Cherry_(including_sour)___healthy",
    "Corn_(maize)___Cercospora_leaf_spot Gray_leaf_spot", "Corn_(maize)___Common_rust_",
    "Corn_(maize)___Northern_Leaf_Blight", "Corn_(maize)___healthy",
    "Grape___Black_rot", "Grape___Esca_(Black_Measles)", "Grape___Leaf_blight_(Isariopsis_Leaf_Spot)",
    "Grape___healthy", "Orange___Haunglongbing_(Citrus_greening)",
    "Peach___Bacterial_spot", "Peach___healthy",
    "Pepper,_bell___Bacterial_spot", "Pepper,_bell___healthy",
    "Potato___Early_blight", "Potato___Late_blight", "Potato___healthy",
    "Raspberry___healthy", "Soybean___healthy", "Squash___Powdery_mildew",
    "Strawberry___Leaf_scorch", "Strawberry___healthy",
    "Tomato___Bacterial_spot", "Tomato___Early_blight", "Tomato___Late_blight",
    "Tomato___Leaf_Mold", "Tomato___Septoria_leaf_spot",
    "Tomato___Spider_mites Two-spotted_spider_mite", "Tomato___Target_Spot",
    "Tomato___Tomato_Yellow_Leaf_Curl_Virus", "Tomato___Tomato_mosaic_virus", "Tomato___healthy",
]
LABEL_TO_IDX = {lbl: idx for idx, lbl in enumerate(ALL_LABELS)}


# ── Model ─────────────────────────────────────────────────────────────────────

def build_model() -> nn.Module:
    """MobileNetV2 with replaced classifier head — matches fasaldoc.tflite architecture."""
    model = models.mobilenet_v2(weights=None)
    model.classifier[1] = nn.Linear(model.last_channel, NUM_CLASSES)
    return model.to(DEVICE)


# ── Synthetic dataset (fallback when no PlantVillage data) ───────────────────

class SyntheticLeafDataset(Dataset):
    """
    Generates random 224x224 tensors with class labels.
    Used when running without the actual PlantVillage dataset.
    """
    def __init__(self, class_indices: list[int], samples_per_class: int = 20):
        self.data: list[tuple] = []
        for cls_idx in class_indices:
            for _ in range(samples_per_class):
                tensor = torch.randn(3, INPUT_SIZE, INPUT_SIZE)
                self.data.append((tensor, cls_idx))
        random.shuffle(self.data)

    def __len__(self):
        return len(self.data)

    def __getitem__(self, idx):
        return self.data[idx]


# ── Real dataset loader ───────────────────────────────────────────────────────

def load_real_datasets(data_dir: str) -> dict[str, Dataset]:
    """
    Loads PlantVillage data directory structure:
        data_dir/
            Apple___Apple_scab/  *.jpg
            ...

    Returns a dict mapping device name → Dataset of its assigned classes.
    """
    from torchvision.datasets import ImageFolder

    transform = transforms.Compose([
        transforms.Resize((INPUT_SIZE, INPUT_SIZE)),
        transforms.ToTensor(),
        transforms.Normalize(mean=[0.485, 0.456, 0.406], std=[0.229, 0.224, 0.225]),
    ])

    full_dataset = ImageFolder(root=data_dir, transform=transform)
    class_to_original_idx = full_dataset.class_to_idx   # e.g. "Apple___Apple_scab" → 0

    datasets: dict[str, Dataset] = {}
    for device_name, class_names in DEVICE_GROUPS.items():
        indices = []
        for cls_name in class_names:
            if cls_name in class_to_original_idx:
                orig_idx = class_to_original_idx[cls_name]
                indices += [i for i, (_, lbl) in enumerate(full_dataset.samples) if lbl == orig_idx]
        datasets[device_name] = Subset(full_dataset, indices)
        print(f"  {device_name}: {len(indices)} samples loaded")

    return datasets


# ── FedAvg ────────────────────────────────────────────────────────────────────

def local_train(
    model: nn.Module,
    dataset: Dataset,
    epochs: int = LOCAL_EPOCHS,
) -> tuple[dict, int, float]:
    """
    Train model locally for `epochs` epochs.
    Returns (weight_delta, sample_count, final_loss).
    """
    initial_weights = copy.deepcopy(model.state_dict())
    loader = DataLoader(dataset, batch_size=BATCH_SIZE, shuffle=True, drop_last=False)
    criterion = nn.CrossEntropyLoss()
    optimizer = optim.Adam(model.parameters(), lr=LEARNING_RATE)

    model.train()
    total_loss = 0.0
    batches = 0
    for _ in range(epochs):
        for inputs, labels in loader:
            inputs, labels = inputs.to(DEVICE), labels.to(DEVICE)
            optimizer.zero_grad()
            outputs = model(inputs)
            loss = criterion(outputs, labels)
            loss.backward()
            optimizer.step()
            total_loss += loss.item()
            batches += 1

    updated_weights = model.state_dict()
    delta = {
        k: updated_weights[k].float() - initial_weights[k].float()
        for k in initial_weights
    }
    avg_loss = total_loss / max(batches, 1)
    return delta, len(dataset), avg_loss


def federated_avg(
    global_model: nn.Module,
    client_results: list[tuple[dict, int, float]],
) -> nn.Module:
    """
    Weighted average of client weight deltas (FedAvg algorithm).
    Applies aggregated delta to the global model.
    """
    total_samples = sum(n for _, n, _ in client_results)
    agg_delta = {k: torch.zeros_like(v) for k, v in global_model.state_dict().items()}

    for delta, n_samples, _ in client_results:
        weight = n_samples / total_samples
        for k in agg_delta:
            agg_delta[k] += delta[k].float() * weight

    new_state = {
        k: global_model.state_dict()[k].float() + agg_delta[k]
        for k in global_model.state_dict()
    }
    global_model.load_state_dict(new_state)
    return global_model


def evaluate(model: nn.Module, datasets: dict[str, Dataset]) -> float:
    """Evaluate global model accuracy across all client datasets."""
    model.eval()
    correct = 0
    total = 0
    with torch.no_grad():
        for dataset in datasets.values():
            loader = DataLoader(dataset, batch_size=BATCH_SIZE)
            for inputs, labels in loader:
                inputs, labels = inputs.to(DEVICE), labels.to(DEVICE)
                outputs = model(inputs)
                _, predicted = torch.max(outputs, 1)
                correct += (predicted == labels).sum().item()
                total += labels.size(0)
    return correct / max(total, 1) * 100.0


# ── Plotting ──────────────────────────────────────────────────────────────────

def plot_results(
    accuracy_history: list[float],
    loss_history: list[list[float]],
    output_path: str,
) -> None:
    rounds = list(range(len(accuracy_history)))
    fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(12, 5))
    fig.suptitle(
        "KisanSathi FasalDoc — Federated Learning Simulation",
        fontsize=14, fontweight="bold"
    )

    # Accuracy plot
    ax1.plot(rounds, accuracy_history, "o-", color="#2E7D32", linewidth=2.5,
             markersize=8, markerfacecolor="#81C784")
    ax1.fill_between(rounds, accuracy_history, alpha=0.15, color="#2E7D32")
    ax1.set_xlabel("Federated Round", fontsize=12)
    ax1.set_ylabel("Global Accuracy (%)", fontsize=12)
    ax1.set_title("Accuracy Improvement Across Rounds", fontsize=12)
    ax1.set_xticks(rounds)
    ax1.set_xticklabels(["Baseline"] + [f"Round {r}" for r in rounds[1:]])
    ax1.grid(True, alpha=0.3)
    ax1.set_ylim(0, 100)
    for r, acc in enumerate(accuracy_history):
        ax1.annotate(f"{acc:.1f}%", (r, acc), textcoords="offset points",
                     xytext=(0, 10), ha="center", fontsize=10, fontweight="bold")

    # Per-device loss plot
    device_names = list(DEVICE_GROUPS.keys())
    colors = ["#1976D2", "#E64A19", "#388E3C"]
    for i, (device_losses, color) in enumerate(zip(zip(*loss_history), colors)):
        ax2.plot(range(1, len(loss_history) + 1), list(device_losses),
                 "s--", color=color, linewidth=2, label=device_names[i], markersize=6)
    ax2.set_xlabel("Federated Round", fontsize=12)
    ax2.set_ylabel("Local Training Loss", fontsize=12)
    ax2.set_title("Per-Device Training Loss", fontsize=12)
    ax2.set_xticks(range(1, len(loss_history) + 1))
    ax2.legend(fontsize=9)
    ax2.grid(True, alpha=0.3)

    plt.tight_layout()
    plt.savefig(output_path, dpi=150, bbox_inches="tight")
    print(f"\n✅ Accuracy graph saved to: {output_path}")
    plt.close()


# ── Main ──────────────────────────────────────────────────────────────────────

def main():
    parser = argparse.ArgumentParser(description="KisanSathi Federated Learning Simulation")
    parser.add_argument("--data_dir", type=str, default=None,
                        help="Path to PlantVillage dataset root directory")
    parser.add_argument("--rounds", type=int, default=NUM_ROUNDS,
                        help="Number of federated rounds (default: 3)")
    parser.add_argument("--epochs", type=int, default=LOCAL_EPOCHS,
                        help="Local training epochs per round (default: 3)")
    parser.add_argument("--samples", type=int, default=20,
                        help="Samples per class for synthetic data (default: 20)")
    args = parser.parse_args()

    print("=" * 60)
    print("  KisanSathi — Federated Learning Simulation")
    print(f"  Device: {DEVICE.upper()} | Rounds: {args.rounds} | Epochs: {args.epochs}")
    print("=" * 60)

    # Load datasets
    if args.data_dir and Path(args.data_dir).exists():
        print(f"\n📂 Loading PlantVillage data from: {args.data_dir}")
        datasets = load_real_datasets(args.data_dir)
    else:
        print("\n⚠️  No data_dir provided — using synthetic random data (demo mode).")
        print("   In production, pass --data_dir /path/to/PlantVillage\n")
        datasets = {}
        for device_name, class_names in DEVICE_GROUPS.items():
            class_indices = [LABEL_TO_IDX[c] for c in class_names if c in LABEL_TO_IDX]
            datasets[device_name] = SyntheticLeafDataset(class_indices, samples_per_class=args.samples)
            print(f"  {device_name}: {len(datasets[device_name])} synthetic samples")

    # Build global model
    print("\n🌐 Initialising global MobileNetV2 model...")
    global_model = build_model()

    # Evaluate baseline (random weights = ~2–3% on 38 classes)
    print("\n📊 Evaluating baseline (random weights)...")
    baseline_acc = evaluate(global_model, datasets)
    accuracy_history = [baseline_acc]
    loss_history: list[list[float]] = []

    print(f"   Baseline accuracy: {baseline_acc:.2f}%")

    # Federated training rounds
    for round_num in range(1, args.rounds + 1):
        print(f"\n{'─' * 50}")
        print(f"  Federated Round {round_num}/{args.rounds}")
        print(f"{'─' * 50}")

        round_losses = []
        client_results = []

        for device_name, dataset in datasets.items():
            print(f"  🔧 {device_name}: local training ({args.epochs} epochs)...", end="", flush=True)
            t0 = time.time()
            local_model = copy.deepcopy(global_model)
            delta, n_samples, loss = local_train(local_model, dataset, epochs=args.epochs)
            elapsed = time.time() - t0
            print(f" loss={loss:.4f} | {n_samples} samples | {elapsed:.1f}s")
            client_results.append((delta, n_samples, loss))
            round_losses.append(loss)

        # Aggregate deltas
        print("  🔀 Aggregating client updates (FedAvg)...")
        global_model = federated_avg(global_model, client_results)

        # Evaluate updated global model
        round_acc = evaluate(global_model, datasets)
        accuracy_history.append(round_acc)
        loss_history.append(round_losses)

        improvement = round_acc - accuracy_history[-2]
        print(f"  📈 Round {round_num} accuracy: {round_acc:.2f}% "
              f"({'↑' if improvement >= 0 else '↓'}{abs(improvement):.2f}%)")

    # Summary table
    print("\n" + "=" * 60)
    print("  RESULTS SUMMARY")
    print("=" * 60)
    print(f"  {'Round':<12} {'Accuracy':>10} {'Delta':>10}")
    print(f"  {'─'*12} {'─'*10} {'─'*10}")
    print(f"  {'Baseline':<12} {accuracy_history[0]:>9.2f}%  {'—':>9}")
    for r in range(1, len(accuracy_history)):
        delta_str = f"{accuracy_history[r] - accuracy_history[r-1]:+.2f}%"
        print(f"  {'Round ' + str(r):<12} {accuracy_history[r]:>9.2f}%  {delta_str:>9}")
    total_gain = accuracy_history[-1] - accuracy_history[0]
    print(f"  {'─'*12} {'─'*10} {'─'*10}")
    print(f"  {'Total gain':<12} {'':>10} {total_gain:>+9.2f}%")
    print("=" * 60)

    # Plot and save
    output_path = os.path.join(os.path.dirname(__file__), "accuracy_graph.png")
    plot_results(accuracy_history, loss_history, output_path)


if __name__ == "__main__":
    main()
