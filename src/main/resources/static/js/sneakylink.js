const state = {
  session: { authenticated: true, displayName: "Sneakerhead Guest", role: "CUSTOMER" },
  shoes: [],
  cart: [],
  fulfillmentOptions: [],
  feedback: []
};

function showToast(msg, isError = false) {
  const el = document.getElementById("toast");
  el.textContent = msg;
  el.style.borderColor = isError ? "#ef4444" : "#38bdf8";
  el.style.display = "block";
  clearTimeout(window._toastTimer);
  window._toastTimer = setTimeout(() => { el.style.display = "none"; }, 3800);
}

async function api(url, options = {}) {
  const res = await fetch(url, {
    headers: { "Content-Type": "application/json", ...(options.headers || {}) },
    ...options
  });
  const data = await res.json().catch(() => ({}));
  if (!res.ok) {
    throw new Error(data.message || data.error || `Request failed (${res.status})`);
  }
  return data;
}

function switchView(viewName) {
  if (viewName === "manager" && state.session.role !== "MANAGER") {
    showToast("Manager access requires role verification with the manager passcode.", true);
    viewName = "auth";
  }
  document.querySelectorAll("[data-view]").forEach(sec => {
    sec.classList.toggle("hidden", sec.dataset.view !== viewName);
  });
  document.querySelectorAll(".nav-btn[data-nav]").forEach(btn => {
    btn.classList.toggle("active", btn.dataset.nav === viewName);
  });
  if (viewName === "checkout") renderCheckout();
  if (viewName === "feedback") loadFeedback();
  if (viewName === "manager") loadManagerData();
}

function updateRoleBadge() {
  const badge = document.getElementById("roleBadge");
  badge.innerHTML = `<span class="role-dot"></span><span><strong>${state.session.role}</strong> &bull; ${escapeHtml(state.session.displayName)}</span>`;
  const mgrBtn = document.getElementById("navManagerBtn");
  mgrBtn.textContent = state.session.role === "MANAGER" ? "Manager Inventory" : "Manager Portal (Locked)";
}

function escapeHtml(str) {
  return String(str ?? "").replace(/[&<>"']/g, m => ({
    "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
  }[m]));
}

async function initSessionAndMetadata() {
  state.session = await api("/api/auth/session");
  updateRoleBadge();

  const meta = await api("/api/shoes/metadata");
  document.getElementById("statTotalModels").textContent = meta.totalModels;

  const colorwaySelect = document.getElementById("filterColorway");
  (meta.colorways || []).forEach(c => {
    const opt = document.createElement("option");
    opt.value = c;
    opt.textContent = c;
    colorwaySelect.appendChild(opt);
  });

  const materialSelect = document.getElementById("filterMaterial");
  (meta.materials || []).forEach(m => {
    const opt = document.createElement("option");
    opt.value = m;
    opt.textContent = m;
    materialSelect.appendChild(opt);
  });

  const sizeSelect = document.getElementById("filterSize");
  (meta.sizes || []).forEach(sz => {
    const opt = document.createElement("option");
    opt.value = sz;
    opt.textContent = `US ${sz}`;
    sizeSelect.appendChild(opt);
  });

  const feedbackShoeSelect = document.getElementById("feedbackShoeId");
  const allShoes = await api("/api/shoes");
  feedbackShoeSelect.innerHTML = `<option value="">General Store / Experience</option>` +
    allShoes.map(s => `<option value="${s.id}">${escapeHtml(s.sku)} - ${escapeHtml(s.name)}</option>`).join("");
}

async function loadShoes() {
  const q = document.getElementById("filterSearch").value;
  const colorway = document.getElementById("filterColorway").value;
  const material = document.getElementById("filterMaterial").value;
  const size = document.getElementById("filterSize").value;

  const params = new URLSearchParams();
  if (q) params.set("q", q);
  if (colorway) params.set("colorway", colorway);
  if (material) params.set("material", material);
  if (size) params.set("size", size);

  state.shoes = await api(`/api/shoes?${params.toString()}`);
  document.getElementById("statShowingCount").textContent = state.shoes.length;
  renderShoeGrid();
}

function renderShoeGrid() {
  const grid = document.getElementById("shoeGrid");
  if (!state.shoes.length) {
    grid.innerHTML = `<div class="panel"><p>No footwear models match the active filters. Reset filters to view all models.</p></div>`;
    return;
  }
  grid.innerHTML = state.shoes.map(shoe => `
    <article class="shoe-card">
      <div class="shoe-img-wrap">
        <img src="${escapeHtml(shoe.imageUrl)}" alt="${escapeHtml(shoe.name)}" loading="lazy"
             onerror="this.src='https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=900&q=80'"/>
        <span class="sku-tag">${escapeHtml(shoe.sku)}</span>
      </div>
      <div class="shoe-body">
        <div class="shoe-brand">${escapeHtml(shoe.brand)} &bull; ${escapeHtml(shoe.category)}</div>
        <h3 class="shoe-name">${escapeHtml(shoe.name)}</h3>
        <div class="shoe-meta"><strong>Colorway:</strong> ${escapeHtml(shoe.colorway)}</div>
        <div class="shoe-meta"><strong>Material:</strong> ${escapeHtml(shoe.material)}</div>
        <div class="shoe-meta"><strong>Sizes:</strong> US ${shoe.minSize}-${shoe.maxSize} &bull; <strong>Stock:</strong> ${shoe.stockQuantity}</div>
        <div class="shoe-footer">
          <span class="price">$${Number(shoe.price).toFixed(2)}</span>
          <div style="display:flex;gap:0.35rem;align-items:center;">
            <select class="select" style="width:auto;padding:0.35rem 0.45rem;font-size:0.78rem;" id="sz-${shoe.id}">
              ${buildSizeOptions(shoe.minSize, shoe.maxSize)}
            </select>
            <button class="btn btn-primary btn-sm" onclick="addToCart(${shoe.id})" ${shoe.stockQuantity < 1 ? "disabled" : ""}>
              ${shoe.stockQuantity < 1 ? "Sold Out" : "+ Cart"}
            </button>
          </div>
        </div>
      </div>
    </article>
  `).join("");
}

function buildSizeOptions(minSz, maxSz) {
  const options = [];
  for (let s = Number(minSz); s <= Number(maxSz) + 0.01; s += 1.0) {
    const val = s.toFixed(1);
    options.push(`<option value="${val}">${val}</option>`);
  }
  return options.join("");
}

async function loadCart() {
  state.cart = await api("/api/cart");
  renderCart();
}

function renderCart() {
  const container = document.getElementById("cartItemsList");
  const countBadge = document.getElementById("cartCountBadge");
  const subtotalEl = document.getElementById("cartSubtotal");

  const totalQty = state.cart.reduce((acc, item) => acc + item.quantity, 0);
  const subtotal = state.cart.reduce((acc, item) => acc + (Number(item.unitPrice) * item.quantity), 0);

  countBadge.textContent = `${totalQty} ${totalQty === 1 ? "pair" : "pairs"}`;
  subtotalEl.textContent = `$${subtotal.toFixed(2)}`;

  if (!state.cart.length) {
    container.innerHTML = `<p class="shoe-meta">Your persistent cart is empty. Select a pair and size to begin.</p>`;
    return;
  }

  container.innerHTML = state.cart.map(item => `
    <div class="cart-item">
      <div style="display:flex;justify-content:space-between;gap:0.5rem;">
        <strong>${escapeHtml(item.shoe.name)}</strong>
        <span>$${(Number(item.unitPrice) * item.quantity).toFixed(2)}</span>
      </div>
      <div class="shoe-meta" style="margin:0.25rem 0;">
        Size US ${escapeHtml(item.selectedSize)} &bull; $${Number(item.unitPrice).toFixed(2)} each
      </div>
      <div style="display:flex;justify-content:space-between;align-items:center;margin-top:0.4rem;">
        <div style="display:flex;gap:0.35rem;align-items:center;">
          <button class="btn btn-secondary btn-sm" onclick="changeCartQty(${item.id}, ${item.quantity - 1})">-</button>
          <span>${item.quantity}</span>
          <button class="btn btn-secondary btn-sm" onclick="changeCartQty(${item.id}, ${item.quantity + 1})">+</button>
        </div>
        <button class="btn btn-secondary btn-sm" onclick="removeCartItem(${item.id})">Remove</button>
      </div>
    </div>
  `).join("");
}

async function addToCart(shoeId) {
  try {
    const sizeSel = document.getElementById(`sz-${shoeId}`);
    const selectedSize = sizeSel ? sizeSel.value : "10.0";
    state.cart = await api("/api/cart/items", {
      method: "POST",
      body: JSON.stringify({ shoeId, selectedSize, quantity: 1 })
    });
    renderCart();
    showToast(`Added US ${selectedSize} to your persistent cart.`);
  } catch (err) {
    showToast(err.message, true);
  }
}

async function changeCartQty(itemId, nextQty) {
  try {
    state.cart = await api(`/api/cart/items/${itemId}`, {
      method: "PATCH",
      body: JSON.stringify({ quantity: nextQty })
    });
    renderCart();
  } catch (err) {
    showToast(err.message, true);
  }
}

async function removeCartItem(itemId) {
  try {
    state.cart = await api(`/api/cart/items/${itemId}`, { method: "DELETE" });
    renderCart();
  } catch (err) {
    showToast(err.message, true);
  }
}

async function renderCheckout() {
  if (!state.fulfillmentOptions.length) {
    state.fulfillmentOptions = await api("/api/fulfillment/options");
  }
  const sel = document.getElementById("checkoutSchedule");
  sel.innerHTML = state.fulfillmentOptions.map(opt => `
    <option value="${escapeHtml(opt.scheduleWindow)}" data-method="${opt.method}" data-fee="${opt.fee}" data-store="${escapeHtml(opt.locationDetail)}">
      [${opt.method === "IN_STORE_PICKUP" ? "Store Pickup" : "Shipping"}] ${escapeHtml(opt.label)} - ${escapeHtml(opt.scheduleWindow)} ($${Number(opt.fee).toFixed(2)})
    </option>
  `).join("");
  onFulfillmentSelectionChange();
  renderCheckoutSummary();
}

function onFulfillmentSelectionChange() {
  const sel = document.getElementById("checkoutSchedule");
  const chosen = sel.options[sel.selectedIndex];
  if (!chosen) return;
  const method = chosen.dataset.method;
  const storeDetail = chosen.dataset.store;
  document.getElementById("shippingFieldsBox").classList.toggle("hidden", method !== "SHIPPING");
  const pickupBox = document.getElementById("pickupFieldsBox");
  pickupBox.classList.toggle("hidden", method !== "IN_STORE_PICKUP");
  document.getElementById("pickupLocationPreview").textContent = storeDetail || "";
  renderCheckoutSummary();
}

function renderCheckoutSummary() {
  const sel = document.getElementById("checkoutSchedule");
  const chosen = sel.options[sel.selectedIndex];
  const fee = chosen ? Number(chosen.dataset.fee || 0) : 0;
  const subtotal = state.cart.reduce((acc, item) => acc + (Number(item.unitPrice) * item.quantity), 0);
  document.getElementById("checkoutSubtotal").textContent = `$${subtotal.toFixed(2)}`;
  document.getElementById("checkoutFee").textContent = `$${fee.toFixed(2)}`;
  document.getElementById("checkoutTotal").textContent = `$${(subtotal + fee).toFixed(2)}`;
}

async function submitCheckout(e) {
  e.preventDefault();
  const sel = document.getElementById("checkoutSchedule");
  const chosen = sel.options[sel.selectedIndex];
  const payload = {
    customerName: document.getElementById("coName").value,
    customerEmail: document.getElementById("coEmail").value,
    shippingAddress: document.getElementById("coAddress").value,
    city: document.getElementById("coCity").value,
    postalCode: document.getElementById("coPostal").value,
    fulfillmentMethod: chosen.dataset.method,
    pickupStore: chosen.dataset.store,
    fulfillmentSchedule: chosen.value,
    paymentMethod: document.getElementById("coPaymentMethod").value,
    paymentReference: document.getElementById("coPaymentRef").value
  };
  try {
    const order = await api("/api/orders/checkout", {
      method: "POST",
      body: JSON.stringify(payload)
    });
    state.cart = [];
    renderCart();
    await loadShoes();
    document.getElementById("orderConfirmationBox").innerHTML = `
      <div class="panel" style="border-color:#10b981;">
        <h3 style="margin-top:0;color:#34d399;">Order Confirmed: ${escapeHtml(order.orderNumber)}</h3>
        <p><strong>Fulfillment:</strong> ${escapeHtml(order.fulfillmentMethod)} - ${escapeHtml(order.fulfillmentSchedule)}</p>
        <p><strong>Payment:</strong> ${escapeHtml(order.paymentMasked)} &bull; <strong>Total:</strong> $${Number(order.total).toFixed(2)}</p>
      </div>`;
    showToast(`Order ${order.orderNumber} placed successfully.`);
  } catch (err) {
    showToast(err.message, true);
  }
}

async function handleRoleLogin(e) {
  e.preventDefault();
  const role = document.getElementById("authRoleSelect").value;
  const displayName = document.getElementById("authNameInput").value;
  const managerPasscode = document.getElementById("authPasscodeInput").value;
  try {
    const resp = await api("/api/auth/role", {
      method: "POST",
      body: JSON.stringify({ role, displayName, managerPasscode })
    });
    state.session = resp;
    updateRoleBadge();
    showToast(resp.message);
    switchView(resp.role === "MANAGER" ? "manager" : "storefront");
  } catch (err) {
    showToast(err.message, true);
  }
}

async function loadManagerData() {
  if (state.session.role !== "MANAGER") return;
  const tbody = document.getElementById("managerInventoryBody");
  tbody.innerHTML = state.shoes.map(s => `
    <tr>
      <td><strong>${escapeHtml(s.sku)}</strong></td>
      <td><input class="input" style="min-width:165px;" id="mgr-name-${s.id}" value="${escapeHtml(s.name)}"/></td>
      <td><input class="input" style="min-width:130px;" id="mgr-color-${s.id}" value="${escapeHtml(s.colorway)}"/></td>
      <td><input class="input" style="min-width:130px;" id="mgr-mat-${s.id}" value="${escapeHtml(s.material)}"/></td>
      <td><input class="input" type="number" step="0.01" style="width:95px;" id="mgr-price-${s.id}" value="${s.price}"/></td>
      <td><input class="input" type="number" min="0" style="width:80px;" id="mgr-stock-${s.id}" value="${s.stockQuantity}"/></td>
      <td><input class="input" style="min-width:190px;" id="mgr-img-${s.id}" value="${escapeHtml(s.imageUrl)}"/></td>
      <td>
        <button class="btn btn-primary btn-sm" onclick="saveShoeRow(${s.id})">Save</button>
      </td>
    </tr>
  `).join("");
}

async function saveShoeRow(id) {
  const existing = state.shoes.find(x => x.id === id);
  if (!existing) return;
  const payload = {
    name: document.getElementById(`mgr-name-${id}`).value,
    brand: existing.brand,
    category: existing.category,
    colorway: document.getElementById(`mgr-color-${id}`).value,
    material: document.getElementById(`mgr-mat-${id}`).value,
    minSize: existing.minSize,
    maxSize: existing.maxSize,
    price: Number(document.getElementById(`mgr-price-${id}`).value),
    stockQuantity: Number(document.getElementById(`mgr-stock-${id}`).value),
    imageUrl: document.getElementById(`mgr-img-${id}`).value,
    description: existing.description,
    featured: existing.featured
  };
  try {
    await api(`/api/shoes/${id}`, { method: "PUT", body: JSON.stringify(payload) });
    showToast(`Updated ${existing.sku} inventory & imagery.`);
    await loadShoes();
    await loadManagerData();
  } catch (err) {
    showToast(err.message, true);
  }
}

async function createNewShoeModel(e) {
  e.preventDefault();
  const payload = {
    name: document.getElementById("newShoeName").value,
    brand: document.getElementById("newShoeBrand").value,
    category: document.getElementById("newShoeCategory").value,
    colorway: document.getElementById("newShoeColorway").value,
    material: document.getElementById("newShoeMaterial").value,
    minSize: Number(document.getElementById("newShoeMinSize").value),
    maxSize: Number(document.getElementById("newShoeMaxSize").value),
    price: Number(document.getElementById("newShoePrice").value),
    stockQuantity: Number(document.getElementById("newShoeStock").value),
    imageUrl: document.getElementById("newShoeImage").value,
    description: document.getElementById("newShoeDesc").value,
    featured: document.getElementById("newShoeFeatured").checked
  };
  try {
    await api("/api/shoes", { method: "POST", body: JSON.stringify(payload) });
    e.target.reset();
    showToast("New footwear model added to catalog.");
    await loadShoes();
    await loadManagerData();
  } catch (err) {
    showToast(err.message, true);
  }
}

async function loadFeedback() {
  const type = document.getElementById("feedbackTypeFilter").value;
  state.feedback = await api(`/api/feedback?type=${encodeURIComponent(type)}`);
  const listEl = document.getElementById("feedbackList");
  if (!state.feedback.length) {
    listEl.innerHTML = `<div class="panel"><p>No feedback posts found for this filter.</p></div>`;
    return;
  }
  listEl.innerHTML = state.feedback.map(post => `
    <div class="panel" style="margin-bottom:0.9rem;">
      <div style="display:flex;justify-content:space-between;align-items:center;gap:0.5rem;flex-wrap:wrap;">
        <div>
          <span class="badge badge-${post.feedbackType}">${post.feedbackType}</span>
          <strong style="margin-left:0.45rem;">${escapeHtml(post.title)}</strong>
        </div>
        <span class="shoe-meta">${"&#9733;".repeat(post.rating)}${"&#9734;".repeat(5 - post.rating)} &bull; by ${escapeHtml(post.authorName)}</span>
      </div>
      ${post.shoe ? `<div class="shoe-meta" style="margin-top:0.35rem;color:#38bdf8;">Model: ${escapeHtml(post.shoe.sku)} - ${escapeHtml(post.shoe.name)}</div>` : ""}
      <p style="margin:0.65rem 0;line-height:1.5;">${escapeHtml(post.message)}</p>
      ${post.managerReply ? `<div style="background:rgba(37,99,235,0.14);border-left:3px solid #38bdf8;padding:0.6rem 0.8rem;border-radius:8px;font-size:0.88rem;"><strong>Manager Response:</strong> ${escapeHtml(post.managerReply)}</div>` : ""}
      ${state.session.role === "MANAGER" ? `
        <div style="display:flex;gap:0.5rem;margin-top:0.7rem;">
          <input class="input" id="reply-input-${post.id}" placeholder="Write official manager response..." value="${escapeHtml(post.managerReply || "")}"/>
          <button class="btn btn-primary btn-sm" onclick="submitManagerReply(${post.id})">Reply</button>
        </div>` : ""}
    </div>
  `).join("");
}

async function submitFeedbackPost(e) {
  e.preventDefault();
  const shoeVal = document.getElementById("feedbackShoeId").value;
  const payload = {
    authorName: document.getElementById("feedbackAuthor").value,
    feedbackType: document.getElementById("feedbackType").value,
    rating: Number(document.getElementById("feedbackRating").value),
    title: document.getElementById("feedbackTitle").value,
    message: document.getElementById("feedbackMessage").value,
    shoeId: shoeVal ? Number(shoeVal) : null
  };
  try {
    await api("/api/feedback", { method: "POST", body: JSON.stringify(payload) });
    e.target.reset();
    showToast("Your feedback post has been published.");
    await loadFeedback();
  } catch (err) {
    showToast(err.message, true);
  }
}

async function submitManagerReply(postId) {
  const input = document.getElementById(`reply-input-${postId}`);
  try {
    await api(`/api/feedback/${postId}/reply`, {
      method: "PATCH",
      body: JSON.stringify({ managerReply: input.value })
    });
    showToast("Manager response saved.");
    await loadFeedback();
  } catch (err) {
    showToast(err.message, true);
  }
}

document.addEventListener("DOMContentLoaded", async () => {
  document.getElementById("authRoleSelect").addEventListener("change", (e) => {
    document.getElementById("passcodeField").classList.toggle("hidden", e.target.value !== "MANAGER");
  });
  document.getElementById("roleAuthForm").addEventListener("submit", handleRoleLogin);
  document.getElementById("checkoutForm").addEventListener("submit", submitCheckout);
  document.getElementById("checkoutSchedule").addEventListener("change", onFulfillmentSelectionChange);
  document.getElementById("feedbackForm").addEventListener("submit", submitFeedbackPost);
  document.getElementById("newShoeForm").addEventListener("submit", createNewShoeModel);

  ["filterSearch", "filterColorway", "filterMaterial", "filterSize"].forEach(id => {
    document.getElementById(id).addEventListener("input", loadShoes);
    document.getElementById(id).addEventListener("change", loadShoes);
  });

  await initSessionAndMetadata();
  await loadShoes();
  await loadCart();
});
