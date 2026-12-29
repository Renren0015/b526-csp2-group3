document.addEventListener('DOMContentLoaded', () => {
    const orderForm = document.querySelector('[data-order-form]');

    if (orderForm) {
        const serviceSelect = orderForm.querySelector('[name="service_id"]');
        const quantityInput = orderForm.querySelector('[name="quantity"]');
        const downPaymentInput = orderForm.querySelector('[name="down_payment"]');
        const optionSelects = {
            SIZE: orderForm.querySelector('[name="size_option_id"]'),
            MATERIAL: orderForm.querySelector('[name="material_option_id"]'),
            PRINT_TYPE: orderForm.querySelector('[name="print_option_id"]'),
        };
        const unitPriceOutput = document.querySelector('[data-unit-price]');
        const totalOutput = document.querySelector('[data-total-amount]');
        const balanceOutput = document.querySelector('[data-balance]');
        const catalogElement = document.getElementById('catalog-data');
        let catalog = {};

        try {
            catalog = catalogElement ? JSON.parse(catalogElement.textContent) : {};
        } catch (error) {
            catalog = {};
        }

        const money = (value) => `PHP ${Number(value || 0).toLocaleString(undefined, {
            minimumFractionDigits: 2,
            maximumFractionDigits: 2,
        })}`;

        const currentService = () => catalog[serviceSelect.value] || null;

        const populateOptionSelects = () => {
            const service = currentService();

            Object.entries(optionSelects).forEach(([type, select]) => {
                const wantedValue = select.dataset.selected || select.value || '';
                select.innerHTML = '';

                const placeholder = document.createElement('option');
                placeholder.value = '';
                placeholder.textContent = service ? `Choose ${type.toLowerCase().replace('_', ' ')}...` : 'Choose service first';
                select.appendChild(placeholder);

                if (!service) {
                    select.value = '';
                    return;
                }

                (service.options[type] || []).forEach((option) => {
                    const element = document.createElement('option');
                    element.value = String(option.id);
                    element.textContent = `${option.name}${Number(option.add_price) > 0 ? ` (+${money(option.add_price)})` : ''}`;
                    element.dataset.price = option.add_price;
                    element.dataset.cost = option.add_cost;
                    select.appendChild(element);
                });

                select.value = wantedValue;
                if (select.value !== wantedValue) {
                    select.value = '';
                }
                select.dataset.selected = select.value;
            });
        };

        const additionFor = (select) => {
            const selected = select.options[select.selectedIndex];
            return selected ? Number(selected.dataset.price || 0) : 0;
        };

        const selectedUnitPrice = () => {
            const service = currentService();
            if (!service) {
                return 0;
            }
            return Number(service.base_price || 0)
                + additionFor(optionSelects.SIZE)
                + additionFor(optionSelects.MATERIAL)
                + additionFor(optionSelects.PRINT_TYPE);
        };

        const values = () => {
            const quantity = Number(quantityInput.value || 0);
            const downPayment = Number(downPaymentInput.value || 0);
            const total = selectedUnitPrice() * quantity;
            const balance = Math.max(total - downPayment, 0);
            return { quantity, downPayment, total, balance };
        };

        const updateCalculation = () => {
            const calculated = values();
            unitPriceOutput.textContent = money(selectedUnitPrice());
            totalOutput.textContent = money(calculated.total);
            balanceOutput.textContent = money(calculated.balance);
        };

        const setError = (input, message) => {
            const error = orderForm.querySelector(`[data-error-for="${input.name}"]`);
            if (message) {
                input.classList.add('is-invalid');
                if (error) {
                    error.textContent = message;
                }
            } else {
                input.classList.remove('is-invalid');
                if (error) {
                    error.textContent = '';
                }
            }
        };

        const validateSelect = (select, message) => {
            if (!select.value) {
                setError(select, message);
                return false;
            }
            setError(select, '');
            return true;
        };

        const validateOrderForm = () => {
            let valid = true;
            const customerName = orderForm.querySelector('[name="customer_name"]');
            const contactNumber = orderForm.querySelector('[name="contact_number"]');
            const calculated = values();

            if (customerName.value.trim().length < 2) {
                setError(customerName, 'Enter the customer name.');
                valid = false;
            } else {
                setError(customerName, '');
            }

            if (!/^[0-9+\-\s()]{7,20}$/.test(contactNumber.value.trim())) {
                setError(contactNumber, 'Enter a valid contact number.');
                valid = false;
            } else {
                setError(contactNumber, '');
            }

            if (!validateSelect(serviceSelect, 'Choose a printing service.')) valid = false;
            if (!validateSelect(optionSelects.SIZE, 'Choose a size.')) valid = false;
            if (!validateSelect(optionSelects.MATERIAL, 'Choose a material.')) valid = false;
            if (!validateSelect(optionSelects.PRINT_TYPE, 'Choose a print type.')) valid = false;

            if (!Number.isInteger(Number(quantityInput.value)) || calculated.quantity < 1 || calculated.quantity > 100000) {
                setError(quantityInput, 'Quantity must be a whole number from 1 to 100000.');
                valid = false;
            } else {
                setError(quantityInput, '');
            }

            if (downPaymentInput.value.trim() === '' || Number.isNaN(calculated.downPayment) || calculated.downPayment < 0) {
                setError(downPaymentInput, 'Enter a valid down payment amount.');
                valid = false;
            } else if (!/^\d+(\.\d{1,2})?$/.test(downPaymentInput.value.trim())) {
                setError(downPaymentInput, 'Use at most 2 decimal places.');
                valid = false;
            } else if (calculated.downPayment > calculated.total) {
                setError(downPaymentInput, 'Down payment cannot be greater than the total amount.');
                valid = false;
            } else {
                setError(downPaymentInput, '');
            }

            return valid;
        };

        serviceSelect.addEventListener('change', () => {
            Object.values(optionSelects).forEach((select) => {
                select.dataset.selected = '';
            });
            populateOptionSelects();
            updateCalculation();
        });

        Object.values(optionSelects).forEach((select) => {
            select.addEventListener('change', () => {
                select.dataset.selected = select.value;
                updateCalculation();
            });
        });

        [serviceSelect, quantityInput, downPaymentInput, ...Object.values(optionSelects)].forEach((input) => {
            input.addEventListener('input', updateCalculation);
            input.addEventListener('change', updateCalculation);
        });

        orderForm.addEventListener('submit', (event) => {
            if (!validateOrderForm()) {
                event.preventDefault();
                orderForm.querySelector('.is-invalid')?.focus();
            }
        });

        populateOptionSelects();
        updateCalculation();
    }

    document.querySelectorAll('[data-confirm]').forEach((element) => {
        element.addEventListener('click', (event) => {
            if (!window.confirm(element.dataset.confirm)) {
                event.preventDefault();
            }
        });
    });
});
