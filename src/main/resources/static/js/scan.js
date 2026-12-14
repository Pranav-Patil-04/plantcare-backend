const form = document.getElementById("scanForm");
const photo = document.getElementById("photo");
const preview = document.getElementById("preview");
const uploadText = document.getElementById("uploadText");
const scanBtn = document.getElementById("scanBtn");
const statusEl = document.getElementById("status");
const result = document.getElementById("result");

photo.addEventListener("change", () => {
  const file = photo.files[0];
  if (!file) return;
  preview.src = URL.createObjectURL(file);
  preview.hidden = false;
  uploadText.hidden = true;
  scanBtn.disabled = false;
  result.hidden = true;
  statusEl.textContent = "";
});

form.addEventListener("submit", async (e) => {
  e.preventDefault();
  scanBtn.disabled = true;
  result.hidden = true;
  statusEl.textContent = "Scanning your plant...";

  const formData = new FormData();
  formData.append("photo", photo.files[0]);

  let data;
  let isDemo = false;

  try {
    const res = await fetch("/api/scan", { method: "POST", body: formData });
    if ([400, 413, 429, 502].includes(res.status)) {
      // the server explained what went wrong (bad file, too many scans, ...): show it
      const err = await res.json().catch(() => ({}));
      statusEl.textContent = err.message || "Could not scan this photo.";
      scanBtn.disabled = false;
      return;
    }
    if (!res.ok) throw new Error("API not available");
    data = await res.json();
    isDemo = !!data.demo;
  } catch (err) {
    isDemo = true;
    data = {
      plant: "Tomato plant",
      health: "Yellow older leaves (possible nitrogen deficiency)",
      fertilizer: "Urea (Nitrogen)",
    };
  }

  document.getElementById("plantName").textContent = data.plant;
  document.getElementById("plantHealth").textContent = data.health;
  document.getElementById("fertName").textContent = data.fertilizer;
  document.getElementById("shopLink").href = "/shop?q=" + encodeURIComponent(data.fertilizer);
  document.getElementById("demoNote").hidden = !isDemo;

  statusEl.textContent = "";
  result.hidden = false;
  scanBtn.disabled = false;
});