// --------------------------------------
// sales.js - versión sin Jasper
// --------------------------------------

// Variables globales
let selectedProduct = null;
let saleItems = [];
const productOriginalStockMap = new Map();

// Utilidades
function showMessage(msg, type = "success") {
    const box = document.getElementById("messageBox");
    box.textContent = msg;
    box.className = "message-box " + type;
    box.style.display = "block";
    setTimeout(() => (box.style.display = "none"), 3000);
}

function showLoading(show) {
    document.getElementById("loadingOverlay").style.display = show ? "flex" : "none";
}

function formatCurrency(value) {
    return parseFloat(value).toFixed(2);
}

function updateSaleTotal() {
    const total = saleItems.reduce((sum, it) => sum + it.subtotal, 0);
    document.getElementById("ventaTotal").textContent = formatCurrency(total);

    const noItemsRow = document.getElementById("no-items-row");
    if (noItemsRow) noItemsRow.style.display = saleItems.length ? "none" : "";
}

function renderSaleItemsTable() {
    const tbody = document.querySelector("#itemsTable tbody");
    Array.from(tbody.children).forEach(tr => {
        if (tr.id !== "no-items-row") tr.remove();
    });

    saleItems.forEach((item, idx) => {
        const tr = tbody.insertRow(0);
        tr.classList.add("item-row");
        tr.dataset.idProducto = item.idProducto;
        tr.innerHTML = `
            <td><img src="${item.rutaImagen || 'https://placehold.co/40x40/f0f0f0/cccccc?text=N/A'}" alt="${item.nombre}"> ${item.nombre}</td>
            <td class="cantidad">${item.cantidad}</td>
            <td>S/. ${formatCurrency(item.precioUnitario)}</td>
            <td>S/. ${formatCurrency(item.subtotal)}</td>
            <td><button type="button" class="btn btn-danger btn-sm" data-index="${idx}">Quitar</button></td>`;
    });

    updateSaleTotal();
}

// Buscar productos
document.getElementById("productSearchInput").addEventListener("input", async function () {
    const query = this.value.trim();
    const resultsDiv = document.getElementById("productSearchResults");
    resultsDiv.innerHTML = "";
    selectedProduct = null;
    document.getElementById("selectedProductDetails").style.display = "none";
    document.getElementById("productQuantityInput").disabled = true;
    document.getElementById("addItemButton").disabled = true;
    if (query.length < 3) return;

    showLoading(true);
    try {
        const res = await fetch(`/web/ventas/productos/buscar?query=${encodeURIComponent(query)}`);
        const products = await res.json();

        if (!products.length) {
            resultsDiv.innerHTML = '<p class="text-muted">No se encontraron productos.</p>';
        } else {
            products.forEach(p => {
                const div = document.createElement("div");
                div.className = "product-search-result";
                div.dataset.productId = p.idProducto;
                div.dataset.productName = p.nombre;
                div.dataset.productPrice = p.precio;
                div.dataset.productStock = p.stock;
                div.dataset.productCategory = p.categoria ? p.categoria.nombre : "Sin categoría";
                div.dataset.productImage = p.rutaImagen || "";
                div.innerHTML = `
                    <img src="${p.rutaImagen || 'https://placehold.co/60x60/f0f0f0/cccccc?text=N/A'}"><div class="product-info"><h5>${p.nombre}</h5><p>Stock: ${p.stock}</p><p class="price">S/. ${formatCurrency(p.precio)}</p></div>`;
                resultsDiv.appendChild(div);

                div.addEventListener("click", () => {
                    resultsDiv.innerHTML = "";
                    const id = parseInt(div.dataset.productId);
                    const stockOriginal = parseInt(div.dataset.productStock);
                    productOriginalStockMap.set(id, stockOriginal);
                    const enCarrito = saleItems.find(it => it.idProducto === id);
                    const stockDisp = stockOriginal - (enCarrito ? enCarrito.cantidad : 0);

                    selectedProduct = {
                        idProducto: id,
                        nombre: div.dataset.productName,
                        precio: parseFloat(div.dataset.productPrice),
                        stock: stockDisp,
                        categoria: div.dataset.productCategory,
                        rutaImagen: div.dataset.productImage,
                    };

                    document.getElementById("selectedProductImage").src = selectedProduct.rutaImagen || 'https://placehold.co/100x100/f0f0f0/cccccc?text=N/A';
                    document.getElementById("selectedProductName").textContent = selectedProduct.nombre;
                    document.getElementById("selectedProductCategory").textContent = selectedProduct.categoria;
                    document.getElementById("selectedProductStock").textContent = selectedProduct.stock;
                    document.getElementById("selectedProductPrice").textContent = formatCurrency(selectedProduct.precio);
                    document.getElementById("selectedProductId").value = selectedProduct.idProducto;

                    const qtyInput = document.getElementById("productQuantityInput");
                    qtyInput.max = selectedProduct.stock;
                    if (selectedProduct.stock <= 0) {
                        qtyInput.value = 0;
                        qtyInput.disabled = true;
                        document.getElementById("addItemButton").disabled = true;
                        showMessage('El producto no tiene stock disponible.', 'error');
                    } else {
                        qtyInput.value = 1;
                        qtyInput.disabled = false;
                        document.getElementById("addItemButton").disabled = false;
                    }

                    document.getElementById("selectedProductDetails").style.display = "flex";
                });
            });
        }
    } catch (err) {
        console.error(err);
        showMessage('Error al buscar productos.', 'error');
    } finally {
        showLoading(false);
    }
});

// Agregar producto
document.getElementById("addItemButton").addEventListener("click", () => {
    if (!selectedProduct) return showMessage('Seleccione un producto.', 'error');
    const qtyInput = document.getElementById("productQuantityInput");
    const qty = parseInt(qtyInput.value);
    if (isNaN(qty) || qty <= 0) return showMessage('Cantidad inválida.', 'error');
    if (qty > selectedProduct.stock) return showMessage(`Máximo permitido: ${selectedProduct.stock}`, 'error');

    const stockOrig = productOriginalStockMap.get(selectedProduct.idProducto);
    const idx = saleItems.findIndex(it => it.idProducto === selectedProduct.idProducto);
    const qtyCarrito = idx !== -1 ? saleItems[idx].cantidad : 0;
    if (qty + qtyCarrito > stockOrig) return showMessage('Stock insuficiente.', 'error');

    if (idx !== -1) {
        saleItems[idx].cantidad += qty;
        saleItems[idx].subtotal = saleItems[idx].cantidad * selectedProduct.precio;
    } else {
        saleItems.push({
            idProducto: selectedProduct.idProducto,
            nombre: selectedProduct.nombre,
            cantidad: qty,
            precioUnitario: selectedProduct.precio,
            subtotal: qty * selectedProduct.precio,
            rutaImagen: selectedProduct.rutaImagen,
        });
    }

    selectedProduct.stock -= qty;
    document.getElementById("selectedProductStock").textContent = selectedProduct.stock;
    qtyInput.max = selectedProduct.stock;
    qtyInput.value = selectedProduct.stock <= 0 ? 0 : 1;
    qtyInput.disabled = selectedProduct.stock <= 0;
    document.getElementById("addItemButton").disabled = selectedProduct.stock <= 0;

    renderSaleItemsTable();
    showMessage(`"${selectedProduct.nombre}" x ${qty} agregado.`, 'success');
});

// Quitar producto
document.querySelector("#itemsTable tbody").addEventListener("click", e => {
    if (!e.target.classList.contains("btn-danger")) return;
    const idx = parseInt(e.target.dataset.index);
    const removed = saleItems.splice(idx, 1)[0];

    if (selectedProduct && selectedProduct.idProducto === removed.idProducto) {
        const stockOrig = productOriginalStockMap.get(selectedProduct.idProducto);
        const enCarrito = saleItems.find(it => it.idProducto === selectedProduct.idProducto);
        selectedProduct.stock = stockOrig - (enCarrito ? enCarrito.cantidad : 0);
        document.getElementById("selectedProductStock").textContent = selectedProduct.stock;
        const qtyInput = document.getElementById("productQuantityInput");
        qtyInput.max = selectedProduct.stock;
        if (selectedProduct.stock > 0) {
            qtyInput.value = 1;
            qtyInput.disabled = false;
            document.getElementById("addItemButton").disabled = false;
        }
    }

    renderSaleItemsTable();
    showMessage(`"${removed.nombre}" quitado.`, 'info');
});

// Registrar venta
document.getElementById("ventaForm").addEventListener("submit", async function (e) {
    e.preventDefault();
    const clienteId = document.getElementById("clienteSelect").value;
    const farmaceuticoId = document.getElementById("farmaceuticoSelect").value;

    if (!clienteId || !farmaceuticoId) return showMessage("Seleccione cliente y farmacéutico.", "error");
    if (saleItems.length === 0) return showMessage("Agregue al menos un producto.", "error");

    showLoading(true);

    const payload = {
        idCliente: parseInt(clienteId),
        idFarmaceutico: parseInt(farmaceuticoId),
        detalles: saleItems.map(item => ({ idProducto: item.idProducto, cantidad: item.cantidad }))
    };

    try {
        const res = await fetch("/web/ventas/guardar-ajax", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });

        const data = await res.json();

        if (res.ok) {
            showMessage(data.mensaje + ` Venta #${data.idVenta}`, "success");

            if (data.urlComprobante) {
                window.open(data.urlComprobante, "_blank"); // ✅ abrir comprobante
            }

            setTimeout(() => {
                window.location.href = "/web/ventas/lista";
            }, 2000);
        } else {
            showMessage(data.error || "Error al registrar venta.", "error");
        }
    } catch (err) {
        console.error(err);
        showMessage("Error de conexión.", "error");
    } finally {
        showLoading(false);
    }
});

// Al cargar
document.addEventListener("DOMContentLoaded", updateSaleTotal);
