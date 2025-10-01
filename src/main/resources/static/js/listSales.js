// JavaScript para manejar el modal de confirmación de eliminación de venta
        const deleteConfirmModal = document.getElementById('deleteConfirmModal');
        deleteConfirmModal.addEventListener('show.bs.modal', function (event) {
            const button = event.relatedTarget; // Botón que disparó el modal
            const ventaId = button.getAttribute('data-venta-id'); // Extraer ID de la venta

            const ventaToDeleteIdStrong = deleteConfirmModal.querySelector('#ventaToDeleteId');
            const confirmDeleteButton = deleteConfirmModal.querySelector('#confirmDeleteButton');

            if (ventaToDeleteIdStrong) {
                ventaToDeleteIdStrong.textContent = ventaId;
            }
            if (confirmDeleteButton) {
                confirmDeleteButton.href = `/web/ventas/eliminar/${ventaId}`;
            }
        });

        // JavaScript para el botón "Generar Reporte"
        document.getElementById('generateReportButton').addEventListener('click', function() {
            const filterForm = document.getElementById('filterForm');
            // Crear una nueva URL para el reporte con los parámetros actuales del formulario
            const reportUrl = new URL('/web/ventas/reporte', window.location.origin);
            const formData = new FormData(filterForm);

            for (let [name, value] of formData.entries()) {
                if (value) { // Solo añadir parámetros con valor
                    reportUrl.searchParams.append(name, value);
                }
            }
            window.open(reportUrl.toString(), '_blank'); // Abre el reporte en una nueva pestaña
        });