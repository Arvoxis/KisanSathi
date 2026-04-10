function normalize(text) {
  return text.toLowerCase().trim();
}

function matchesLandSize(filter, userLand) {
  filter = normalize(filter);
  userLand = normalize(userLand);

  if (filter === "all") return true;

  if (filter.includes("up to 2") && userLand === "small") return true;
  if (filter.includes("small") && userLand === "small") return true;
  if (filter.includes("medium") && userLand === "medium") return true;

  return false;
}

function matchesCrop(filter, userCrop) {
  filter = normalize(filter);
  userCrop = normalize(userCrop);

  if (filter === "all") return true;

  return filter.includes(userCrop);
}

function matchesState(filter, userState) {
  filter = normalize(filter);
  userState = normalize(userState);

  return filter === "all" || filter === userState;
}

function filterSchemes(data, state, crop, landSize) {
  return data.filter(scheme =>
    matchesState(scheme.state, state) &&
    matchesCrop(scheme.crop_type, crop) &&
    matchesLandSize(scheme.land_size_filter, landSize)
  );
}