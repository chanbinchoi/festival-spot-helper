const FESTIVAL_CENTER = { lat: 35.1280, lng: 136.9050 };
const CHECK_IN_LIMIT_METERS = 20;
const CHECKED_IN_STORAGE_KEY = "checkedInSpots";
const CATEGORY_ALL = "all";
const SPOTS_API_PATH = "/api/spots";

const mapStyles = [
  { featureType: "poi", stylers: [{ visibility: "off" }] },
  { featureType: "transit", stylers: [{ visibility: "off" }] },
  { featureType: "administrative", elementType: "labels", stylers: [{ visibility: "off" }] },
  { featureType: "landscape", stylers: [{ color: "#fff6df" }] },
  { featureType: "landscape.man_made", stylers: [{ color: "#fff2cc" }] },
  { featureType: "landscape.natural", stylers: [{ color: "#eaf8dc" }] },
  { featureType: "road", elementType: "geometry", stylers: [{ color: "#ffffff" }] },
  { featureType: "road", elementType: "geometry.stroke", stylers: [{ color: "#ffd6e5" }] },
  { featureType: "road", elementType: "labels.text.fill", stylers: [{ color: "#8c7d9b" }] },
  { featureType: "road", elementType: "labels.text.stroke", stylers: [{ color: "#fffdf5" }] },
  { featureType: "water", stylers: [{ color: "#bdeaff" }] }
];

let map;
let userMarker;
let currentUserPosition = null;
let selectedSpot = null;
let activeCategory = CATEGORY_ALL;
let toastTimer = null;
let HtmlMarker;
let spots = [];
const spotMarkers = new Map();
const markerElements = new Map();

window.initFestivalMap = async function initFestivalMap() {
  HtmlMarker = class extends google.maps.OverlayView {
    constructor(position, element, mapInstance) {
      super();
      this.position = position;
      this.element = element;
      this.setMap(mapInstance);
    }

    onAdd() {
      this.getPanes().overlayMouseTarget.appendChild(this.element);
    }

    draw() {
      const projection = this.getProjection();
      if (!projection) return;
      const point = projection.fromLatLngToDivPixel(
        new google.maps.LatLng(this.position.lat, this.position.lng)
      );
      this.element.style.left = `${point.x}px`;
      this.element.style.top = `${point.y}px`;
      this.element.style.position = "absolute";
    }

    onRemove() {
      this.element.remove();
    }

    setPosition(position) {
      this.position = position;
      this.draw();
    }
  };

  map = new google.maps.Map(document.getElementById("map"), {
    center: FESTIVAL_CENTER,
    zoom: 16,
    disableDefaultUI: true,
    clickableIcons: false,
    gestureHandling: "greedy",
    styles: mapStyles
  });

  bindUiEvents();

  try {
    spots = await fetchSpots();
  } catch {
    showToast("スポット情報を読み込めませんでした。時間をおいて再読み込みしてください。");
    spots = [];
  }

  spots.forEach((spot, index) => {
    const markerElement = document.createElement("button");
    markerElement.type = "button";
    markerElement.className = `spot-marker ${spot.className || "festival"}`;
    markerElement.classList.add(spot.category);
    markerElement.textContent = spot.emoji;
    markerElement.style.animationDelay = `${index * 0.18}s`;
    markerElement.setAttribute("aria-label", spot.name);
    markerElement.addEventListener("click", () => openBottomSheet(spot));
    markerElements.set(spot.id, markerElement);
    updateMarkerCheckedInState(spot.id);

    const marker = new HtmlMarker(getSpotPosition(spot), markerElement, map);
    spotMarkers.set(spot.id, marker);
  });

  applyCategoryFilter(activeCategory);
  startWatchingLocation();
};

async function fetchSpots() {
  const response = await fetch(SPOTS_API_PATH, {
    headers: { Accept: "application/json" }
  });

  if (!response.ok) {
    throw new Error(`Failed to load spots: ${response.status}`);
  }

  return response.json();
}

function bindUiEvents() {
  document.getElementById("closeSheet").addEventListener("click", closeBottomSheet);
  document.getElementById("locateButton").addEventListener("click", moveToUserOrCenter);
  document.querySelectorAll(".category-chip").forEach((chip) => {
    chip.addEventListener("click", () => {
      const category = chip.dataset.category || CATEGORY_ALL;
      setActiveCategory(category);
    });
  });
  document.getElementById("stampButton").addEventListener("click", () => {
    if (!selectedSpot || !currentUserPosition) return;
    if (isSpotCheckedIn(selectedSpot.id)) return;
    const distance = getDistanceMeters(currentUserPosition, getSpotPosition(selectedSpot));
    if (distance <= CHECK_IN_LIMIT_METERS) {
      saveCheckedInSpot(selectedSpot.id);
      updateMarkerCheckedInState(selectedSpot.id);
      updateDistanceUi();
      showToast(`${selectedSpot.name} のスタンプを獲得しました！`);
    }
  });
}

function startWatchingLocation() {
  if (!navigator.geolocation) {
    showToast("このブラウザでは位置情報を利用できません。");
    updateDistanceUi();
    return;
  }

  navigator.geolocation.watchPosition(
    (position) => {
      currentUserPosition = {
        lat: position.coords.latitude,
        lng: position.coords.longitude
      };

      if (!userMarker) {
        const userElement = document.createElement("div");
        userElement.className = "user-dot";
        userElement.setAttribute("aria-label", "現在地");
        userMarker = new HtmlMarker(currentUserPosition, userElement, map);
        map.panTo(currentUserPosition);
      } else {
        userMarker.setPosition(currentUserPosition);
      }

      updateDistanceUi();
    },
    () => {
      showToast("位置情報を許可すると、距離とチェックイン状況を確認できます。");
      updateDistanceUi();
    },
    {
      enableHighAccuracy: true,
      maximumAge: 1000,
      timeout: 10000
    }
  );
}

function openBottomSheet(spot) {
  selectedSpot = spot;
  document.getElementById("spotName").textContent = spot.name;
  document.getElementById("spotDesc").textContent = spot.description || "熱田まつりで立ち寄りたいおすすめスポットです。";
  document.getElementById("bottomSheet").classList.add("open");
  map.panTo(getSpotPosition(spot));
  updateDistanceUi();
}

function closeBottomSheet() {
  document.getElementById("bottomSheet").classList.remove("open");
}

function setActiveCategory(category) {
  activeCategory = category;
  document.querySelectorAll(".category-chip").forEach((chip) => {
    chip.classList.toggle("active", chip.dataset.category === category);
  });
  applyCategoryFilter(category);
}

function applyCategoryFilter(category) {
  spots.forEach((spot) => {
    const marker = spotMarkers.get(spot.id);
    if (!marker) return;
    const shouldShow = category === CATEGORY_ALL || spot.category === category;
    marker.setMap(shouldShow ? map : null);
  });

  if (selectedSpot && category !== CATEGORY_ALL && selectedSpot.category !== category) {
    closeBottomSheet();
  }
}

function moveToUserOrCenter() {
  map.panTo(currentUserPosition || FESTIVAL_CENTER);
  map.setZoom(16);
}

function updateDistanceUi() {
  const stampButton = document.getElementById("stampButton");

  if (!selectedSpot) return;

  stampButton.classList.remove("active", "checked-in");

  if (isSpotCheckedIn(selectedSpot.id)) {
    stampButton.textContent = "✅ チェックイン済み";
    stampButton.disabled = true;
    stampButton.classList.add("checked-in");
    return;
  }

  if (!currentUserPosition) {
    stampButton.textContent = "現在の距離: -- m（もう少し近づいてください）";
    stampButton.disabled = true;
    return;
  }

  const distance = getDistanceMeters(currentUserPosition, getSpotPosition(selectedSpot));

  if (distance <= CHECK_IN_LIMIT_METERS) {
    stampButton.textContent = "📍 スタンプを押す！(チェックイン)";
    stampButton.disabled = false;
    stampButton.classList.add("active");
  } else if (distance > 1000) {
    stampButton.textContent = `現在の距離: ${formatKilometers(distance)} km (目的地に向かって出発！)`;
    stampButton.disabled = true;
  } else {
    stampButton.textContent = `現在の距離: ${Math.round(distance)} m (もう少し近づいてください)`;
    stampButton.disabled = true;
  }
}

function getDistanceMeters(from, to) {
  const earthRadiusMeters = 6371000;
  const fromLat = toRadians(from.lat);
  const toLat = toRadians(to.lat);
  const deltaLat = toRadians(to.lat - from.lat);
  const deltaLng = toRadians(to.lng - from.lng);

  const a =
    Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2) +
    Math.cos(fromLat) * Math.cos(toLat) *
    Math.sin(deltaLng / 2) * Math.sin(deltaLng / 2);

  const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
  return earthRadiusMeters * c;
}

function getSpotPosition(spot) {
  return { lat: spot.lat, lng: spot.lng };
}

function getCheckedInSpotIds() {
  try {
    const value = localStorage.getItem(CHECKED_IN_STORAGE_KEY);
    const spotIds = JSON.parse(value || "[]");
    return Array.isArray(spotIds) ? spotIds : [];
  } catch {
    return [];
  }
}

function isSpotCheckedIn(spotId) {
  return getCheckedInSpotIds().includes(spotId);
}

function saveCheckedInSpot(spotId) {
  const checkedInSpotIds = getCheckedInSpotIds();
  if (!checkedInSpotIds.includes(spotId)) {
    checkedInSpotIds.push(spotId);
    localStorage.setItem(CHECKED_IN_STORAGE_KEY, JSON.stringify(checkedInSpotIds));
  }
}

function updateMarkerCheckedInState(spotId) {
  const markerElement = markerElements.get(spotId);
  if (!markerElement) return;
  markerElement.classList.toggle("checked-in", isSpotCheckedIn(spotId));
}

function formatKilometers(distanceMeters) {
  return (distanceMeters / 1000).toFixed(1);
}

function toRadians(value) {
  return value * Math.PI / 180;
}

function showToast(message) {
  const toast = document.getElementById("toast");
  toast.textContent = message;
  toast.classList.add("show");
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => toast.classList.remove("show"), 2200);
}
