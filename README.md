# KisanSathi

An agricultural advisory platform that helps farmers identify crop diseases and choose suitable crops, built to work offline first for areas with limited connectivity.

## Overview

KisanSathi puts practical machine learning in a farmer's hands. A user can photograph a leaf to identify a disease, get a crop recommendation based on soil and local conditions, and receive a simple risk score, all without a constant internet connection.

## Features

- **FasalDoc disease scanner:** a MobileNetV2 classifier fine tuned on the PlantVillage dataset across 38 disease classes, identifying crop diseases from a single leaf photo
- **On device inference:** the model is exported to TensorFlow Lite so classification runs locally with no server round trip
- **Crop recommendation:** a Random Forest model that suggests suitable crops from soil, rainfall, season, and location inputs
- **Risk scoring:** a weighted, statistically normalized score from 0 to 100 that returns ranked, reasoned suggestions rather than a single opaque answer
- **Built for the Indian farming context,** around the real constraints of low connectivity and low end devices

## Model performance

FasalDoc reaches roughly 92 percent validation accuracy across 38 PlantVillage classes. Numbers come from the training runs in this repository, so re run the notebooks to reproduce them.

## Tech stack

Python, TensorFlow, Keras, TensorFlow Lite, scikit-learn, Pandas, NumPy, Jupyter

## Getting started

```bash
git clone https://github.com/Arvoxis/KisanSathi.git
cd KisanSathi
pip install -r requirements.txt
```

Open the notebooks to explore training and evaluation, or load the exported `.tflite` model for inference. Please confirm exact file paths and run steps against the current repository layout.

## Roadmap

- Multi language interface for wider regional access
- Weather and market price integration
- Expanding the dataset beyond PlantVillage to field captured images
