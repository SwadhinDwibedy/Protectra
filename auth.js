import { initializeApp } from "https://www.gstatic.com/firebasejs/10.7.1/firebase-app.js";
import { getAuth, createUserWithEmailAndPassword, signInWithEmailAndPassword } from "https://www.gstatic.com/firebasejs/10.7.1/firebase-auth.js";
import { getDatabase, ref, set } from "https://www.gstatic.com/firebasejs/10.7.1/firebase-database.js";

// 🔹 Your Firebase config
const firebaseConfig = {
  apiKey: "AIzaSyAFx37ZJQh8Y9qwliTgg1dnkZB5qkfKn30",
  authDomain: "soldier-health-93edc.firebaseapp.com",
  databaseURL: "https://soldier-health-93edc-default-rtdb.asia-southeast1.firebasedatabase.app",
  projectId: "soldier-health-93edc",
  storageBucket: "soldier-health-93edc.firebasestorage.app",
  messagingSenderId: "586128462860",
  appId: "1:586128462860:web:32e29fc3cc7ca5fd74ca29",
  measurementId: "G-WDHRZ58E45"
};

const app = initializeApp(firebaseConfig);
const auth = getAuth(app);
const db = getDatabase(app);

// Signup
document.getElementById("signupBtn").addEventListener("click", () => {
  const email = document.getElementById("signupEmail").value;
  const password = document.getElementById("signupPassword").value;

  createUserWithEmailAndPassword(auth, email, password)
    .then((userCredential) => {
      const user = userCredential.user;

      // Save user to database
      set(ref(db, "users/" + user.uid), {
        email: email,
        createdAt: new Date().toISOString()
      });

      alert("✅ Account Created Successfully!");
      window.location.href = "index.html"; // redirect to dashboard
    })
    .catch((error) => {
      alert("❌ " + error.message);
    });
});

// Login
document.getElementById("loginBtn").addEventListener("click", () => {
  const email = document.getElementById("loginEmail").value;
  const password = document.getElementById("loginPassword").value;

  signInWithEmailAndPassword(auth, email, password)
    .then(() => {
      alert("✅ Login Successful!");
      window.location.href = "index.html"; // redirect to dashboard
    })
    .catch((error) => {
      alert("❌ " + error.message);
    });
});

// Toggle forms
window.showLogin = function () {
  document.getElementById("signupForm").classList.add("hidden");
  document.getElementById("loginForm").classList.remove("hidden");
};
window.showSignup = function () {
  document.getElementById("loginForm").classList.add("hidden");
  document.getElementById("signupForm").classList.remove("hidden");
};
