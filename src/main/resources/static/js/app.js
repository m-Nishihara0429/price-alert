const API_BASE = "/api/products";

const form = document.getElementById("register-form");
const messageEl = document.getElementById("register-message");
const listEl = document.getElementById("product-list");
const historySection = document.getElementById("history-section");
const historyTitle = document.getElementById("history-title");
let chartInstance = null;

async function loadProducts() {
  const res = await fetch(API_BASE);
  const products = await res.json();

  if (products.length === 0) {
    listEl.innerHTML = '<p class="empty">まだ商品が登録されていません。</p>';
    return;
  }

  listEl.innerHTML = products.map(renderProductItem).join("");

  listEl.querySelectorAll("[data-action='history']").forEach(btn => {
    btn.addEventListener("click", () => showHistory(btn.dataset.id, btn.dataset.name));
  });
  listEl.querySelectorAll("[data-action='delete']").forEach(btn => {
    btn.addEventListener("click", () => deleteProduct(btn.dataset.id));
  });
}

function renderProductItem(p) {
  const image = p.imageUrl ? `<img src="${p.imageUrl}" alt="">` : "";
  const target = p.targetPrice ? `/ 目標 ${p.targetPrice}円` : "";
  return `
    <div class="product-item">
      ${image}
      <div class="info">
        <p class="name"><a href="${p.itemUrl}" target="_blank" rel="noopener">${escapeHtml(p.name)}</a></p>
        <p class="price">現在価格: ${p.lastKnownPrice ?? "-"}円 ${target}</p>
      </div>
      <div class="actions">
        <button class="secondary" data-action="history" data-id="${p.id}" data-name="${escapeHtml(p.name)}">推移</button>
        <button class="danger" data-action="delete" data-id="${p.id}">削除</button>
      </div>
    </div>
  `;
}

function escapeHtml(str) {
  const div = document.createElement("div");
  div.textContent = str ?? "";
  return div.innerHTML;
}

async function showHistory(id, name) {
  const res = await fetch(`${API_BASE}/${id}/history`);
  const history = await res.json();

  historySection.hidden = false;
  historyTitle.textContent = `価格推移: ${name}`;

  const sorted = [...history].reverse();
  const labels = sorted.map(h => new Date(h.checkedAt).toLocaleString("ja-JP"));
  const prices = sorted.map(h => h.price);

  if (chartInstance) chartInstance.destroy();
  chartInstance = new Chart(document.getElementById("history-chart"), {
    type: "line",
    data: {
      labels,
      datasets: [{
        label: "価格(円)",
        data: prices,
        borderColor: "#bf0000",
        tension: 0.2,
      }],
    },
    options: { scales: { y: { beginAtZero: false } } },
  });

  historySection.scrollIntoView({ behavior: "smooth" });
}

async function deleteProduct(id) {
  if (!confirm("この商品の監視を停止しますか?")) return;
  await fetch(`${API_BASE}/${id}`, { method: "DELETE" });
  await loadProducts();
}

form.addEventListener("submit", async (e) => {
  e.preventDefault();
  const keyword = document.getElementById("keyword").value.trim();
  const targetPriceRaw = document.getElementById("target-price").value;
  const targetPrice = targetPriceRaw ? Number(targetPriceRaw) : null;

  messageEl.textContent = "登録中...";
  try {
    const res = await fetch(API_BASE, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ keyword, targetPrice }),
    });
    if (!res.ok) {
      const err = await res.json().catch(() => ({}));
      throw new Error(err.error || "登録に失敗しました");
    }
    form.reset();
    messageEl.textContent = "登録しました。";
    await loadProducts();
  } catch (err) {
    messageEl.textContent = err.message;
  }
});

loadProducts();
