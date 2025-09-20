import { initializeApp } from "https://www.gstatic.com/firebasejs/10.7.1/firebase-app.js";
import { getDatabase, ref, onValue } from "https://www.gstatic.com/firebasejs/10.7.1/firebase-database.js";
import { getAuth, onAuthStateChanged, signOut } from "https://www.gstatic.com/firebasejs/10.7.1/firebase-auth.js";

// 🔹 Replace with YOUR Firebase config
const firebaseConfig = {
  apiKey: "AIzaSyArwg1WTCs4H-vty4pDyz4okovtEqXxtV0",
  authDomain: "yodharaksha.firebaseapp.com",
  databaseURL: "https://yodharaksha-default-rtdb.firebaseio.com",
  projectId: "yodharaksha",
  storageBucket: "yodharaksha.firebasestorage.app",
  messagingSenderId: "212593667710",
  appId: "1:212593667710:web:ca2f145f2ac73d2363b22f",
  measurementId: "G-JMD6DH1LWW"
};

const app = initializeApp(firebaseConfig);
const db = getDatabase(app);
const auth = getAuth(app);



const soldierRef = ref(db, "saftey");

onValue(soldierRef, (snapshot) => {
  if (snapshot.exists()) {
    const data = snapshot.val();
    console.log("Fetched Data:", data);

    // Update your dashboard
    document.getElementById("tempValue").innerText = data.bodyTemp + " °C";
    document.getElementById("heartValue").innerText = data.heartRate + " BPM";
    document.getElementById("oxygenValue").innerText = data.oxygen + " %";
    document.getElementById("pulseValue").innerText = data.pulse + " BPM";
    document.getElementById("ecgValue").innerText = data.ecg;
    document.getElementById("pressureValue").innerText = data.bloodPressure;

    // Status check
    document.getElementById("tempStatus").innerText =
      data.bodyTemp > 37.5 ? "⚠️ High Fever" : "✅ Normal";

    // Last updated time
    document.getElementById("lastUpdated").innerText = new Date().toLocaleTimeString();
  } else {
    console.log("No data available at 'saftey'");
  }
});
// ✅ Body Map
fetch("bodymap.json")
  .then(response => response.json())
  .then(data => {
    const container = document.getElementById("bodyMap");

    // Add body image
    const img = document.createElement("img");
    img.src = data.image;
    container.appendChild(img);

    // Add hotspots
    data.hotspots.forEach(h => {
      const spot = document.createElement("div");
      spot.classList.add("hotspot");
      spot.style.left = h.x + "%";
      spot.style.top = h.y + "%";
      spot.title = h.label; // Tooltip
      container.appendChild(spot);
    });
  });

// ✅ Google Map
let map, marker;

window.initMap = function(lat = 20.223325, lng = 85.774675) {
  map = new google.maps.Map(document.getElementById("map"), {
    center: { lat, lng },
    zoom: 14,
  });
  marker = new google.maps.Marker({
    position: { lat, lng },
    map: map,
    title: "Soldier Location",
  });
};

// ✅ Status Functions
function getTempStatus(t) {
  if (t < 36.1 || t > 37.5) return {text: "Danger", cls:"danger"};
  if (t < 36.5 || t > 37.0) return {text: "Warning", cls:"warning"};
  return {text: "Normal", cls:"normal"};
}
function getHeartStatus(h) {
  if (h < 60 || h > 100) return {text: "Danger", cls:"danger"};
  if (h < 70 || h > 90) return {text: "Warning", cls:"warning"};
  return {text: "Normal", cls:"normal"};
}
function getOxygenStatus(o) {
  if (o < 95) return {text: "Danger", cls:"danger"};
  if (o < 98) return {text: "Warning", cls:"warning"};
  return {text: "Normal", cls:"normal"};
}
function getPressureStatus(sys, dia) {
  if (sys > 140 || dia > 90) return {text: "High", cls:"danger"};
  if (sys < 90 || dia < 60) return {text: "Low", cls:"warning"};
  return {text: "Normal", cls:"normal"};
}
function getPulseStatus(p) {
  if (p < 60 || p > 100) return {text: "Danger", cls:"danger"};
  if (p < 70 || p > 90) return {text: "Warning", cls:"warning"};
  return {text: "Normal", cls:"normal"};
}
function getECGStatus(e) {
  if (e < 0.5 || e > 2.0) return {text: "Abnormal", cls:"danger"};
  return {text: "Normal", cls:"normal"};
}

// ✅ Listen for realtime updates
onValue(dataRef, (snapshot) => {
  const data = snapshot.val();
  if (!data) return;

  // Temperature
  tempValue.textContent = data.temperature + " °C";
  const ts = getTempStatus(data.temperature);
  tempStatus.textContent = ts.text;
  tempStatus.className = "status " + ts.cls;

  // Heart Rate
  heartValue.textContent = data.heartRate + " BPM";
  const hs = getHeartStatus(data.heartRate);
  heartStatus.textContent = hs.text;
  heartStatus.className = "status " + hs.cls;

  // Oxygen
  oxygenValue.textContent = data.bloodOxygen + " %";
  const os = getOxygenStatus(data.bloodOxygen);
  oxygenStatus.textContent = os.text;
  oxygenStatus.className = "status " + os.cls;

  // Pressure
  if (data.bloodPressure) {
    pressureValue.textContent =
      data.bloodPressure.systolic + "/" + data.bloodPressure.diastolic + " mmHg";
    const ps = getPressureStatus(
      data.bloodPressure.systolic,
      data.bloodPressure.diastolic
    );
    pressureStatus.textContent = ps.text;
    pressureStatus.className = "status " + ps.cls;
  }

  // Pulse Rate
  if (data.pulseRate) {
    pulseValue.textContent = data.pulseRate + " BPM";
    const ps = getPulseStatus(data.pulseRate);
    pulseStatus.textContent = ps.text;
    pulseStatus.className = "status " + ps.cls;
  }

  // ECG
  if (data.ecg) {
    ecgValue.textContent = data.ecg + " mV";
    const es = getECGStatus(data.ecg);
    ecgStatus.textContent = es.text;
    ecgStatus.className = "status " + es.cls;
  }

  // ✅ Live Location
  if (data.location) {
    const lat = data.location.latitude;
    const lng = data.location.longitude;
    if (!map) {
      window.initMap(lat, lng);
    } else {
      const pos = { lat, lng };
      marker.setPosition(pos);
      map.setCenter(pos);
    }
  }

  // Last Updated
  lastUpdated.textContent = new Date().toLocaleTimeString();
});

// ---------------- AUTH STATE CHECK ---------------- //
onAuthStateChanged(auth, (user) => {
  if (!user) {
    window.location.href = "login.html"; 
  } else {
    console.log("Logged in as:", user.email);
  }
});

// ✅ Logout Button (must exist in HTML)
const logoutBtn = document.getElementById("logoutBtn");
if (logoutBtn) {
  logoutBtn.addEventListener("click", () => {
    signOut(auth).then(() => {
      window.location.href = "login.html";
    });
  });
}
