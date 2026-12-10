(function () {
    'use strict';

    const forms = document.querySelectorAll('form[data-live-validation]');

    function errorElements(form, field, control) {
        const item = control && control.closest('[data-validation-item]');
        if (item) {
            return Array.from(item.querySelectorAll('[data-validation-error-for]'));
        }
        return Array.from(form.querySelectorAll('[data-validation-error-for]'))
            .filter(element => element.dataset.validationErrorFor === field
                && !element.hasAttribute('data-validation-group-error'));
    }

    function getOrCreateError(form, field, control) {
        const existing = errorElements(form, field, control);
        if (existing.length) {
            return existing;
        }

        const error = document.createElement('span');
        error.className = 'field-error';
        error.dataset.validationErrorFor = field;
        error.hidden = true;
        if (control && control.closest('[data-validation-item]')) {
            control.closest('[data-validation-item]').appendChild(error);
        } else if (control) {
            control.insertAdjacentElement('afterend', error);
        }
        return [error];
    }

    function fieldMessage(control) {
        const value = control.value;
        if (control.type === 'file') {
            if (control.required && !control.files.length) {
                return control.dataset.requiredMessage || 'Selecciona un archivo.';
            }
            return control.dataset.photoError || '';
        }
        if (control.required && !value.trim()) {
            return control.dataset.requiredMessage || 'Este campo es obligatorio.';
        }
        if (!value) {
            return '';
        }
        if (control.dataset.maxUtf8Bytes
                && new TextEncoder().encode(value).length > Number(control.dataset.maxUtf8Bytes)) {
            return control.dataset.byteLimitMessage || 'El valor supera la longitud permitida.';
        }
        if (control.minLength > 0 && value.length < control.minLength) {
            return control.dataset.minLengthMessage || `Ingresa al menos ${control.minLength} caracteres.`;
        }
        if (control.maxLength > 0 && value.length > control.maxLength) {
            return control.dataset.maxLengthMessage || `Ingresa como máximo ${control.maxLength} caracteres.`;
        }
        const pattern = control.dataset.validationPattern || control.pattern;
        if (pattern) {
            try {
                const match = value.match(new RegExp(`^(?:${pattern})$`, 'u'));
                if (!match || match[0] !== value) {
                    return control.dataset.patternMessage || 'Revisa el formato de este campo.';
                }
            } catch (error) {
                console.error('No se pudo evaluar la regla de validación del formulario.', error);
                return 'No se pudo validar este campo.';
            }
        }
        if (control.type === 'email' && control.validity.typeMismatch) {
            return control.dataset.typeMessage || 'Ingresa una dirección de correo electrónico válida.';
        }
        return '';
    }

    function updateControl(form, control) {
        const field = control.dataset.validationField || control.name;
        if (!field) {
            return false;
        }

        const message = fieldMessage(control);
        const errors = getOrCreateError(form, field, control);
        errors.forEach((error, index) => {
            error.textContent = index === 0 ? message : '';
            error.hidden = !message || index > 0;
        });
        control.setAttribute('aria-invalid', String(Boolean(message)));
        return !message;
    }

    function updateGroup(form, list) {
        const field = list.dataset.validationList;
        const inputs = Array.from(list.querySelectorAll('input:not([type="file"])'));
        let groupErrors = Array.from(form.querySelectorAll('[data-validation-group-error]'))
            .filter(error => error.dataset.validationGroupError === field);
        const values = inputs.map(input => input.value.trim()).filter(Boolean);
        let message = '';

        if (inputs.length < Number(list.dataset.minItems || 1)) {
            message = list.dataset.minMessage || `Agrega al menos un ${field === 'phones' ? 'teléfono' : 'correo electrónico'}.`;
        } else if (field === 'emails') {
            const normalized = values.map(value => value.toLowerCase());
            if (normalized.some((value, index) => normalized.indexOf(value) !== index)) {
                message = 'No repitas direcciones de correo en el mismo contacto.';
            }
        }

        if (!groupErrors.length) {
            const error = document.createElement('span');
            error.className = 'field-error';
            error.dataset.validationGroupError = field;
            error.hidden = true;
            list.insertAdjacentElement('afterend', error);
            groupErrors = [error];
        }
        groupErrors.forEach(error => {
            error.textContent = message;
            error.hidden = !message;
        });
        return !message;
    }

    function validateForm(form, markAll) {
        let valid = true;
        const controls = Array.from(form.querySelectorAll('input, select, textarea'))
            .filter(control => !control.disabled);

        controls.forEach(control => {
            if (markAll) {
                control.dataset.validationTouched = 'true';
            }
            if (control.dataset.validationTouched === 'true' || markAll) {
                valid = updateControl(form, control) && valid;
            }
        });

        form.querySelectorAll('[data-validation-list]').forEach(list => {
            const touched = markAll || Array.from(list.querySelectorAll('input'))
                .some(input => input.dataset.validationTouched === 'true');
            if (touched) {
                valid = updateGroup(form, list) && valid;
            }
        });
        return valid;
    }

    function addListItem(form, list) {
        const field = list.dataset.validationList;
        const item = document.createElement('div');
        item.className = 'stack compact';
        item.dataset.validationItem = '';

        const input = document.createElement('input');
        input.name = field;
        input.dataset.validationField = field;
        input.dataset.validationTouched = 'true';
        input.required = true;
        input.setAttribute('aria-label', field === 'phones' ? 'Teléfono' : 'Correo electrónico');
        if (field === 'phones') {
            input.inputMode = 'numeric';
            input.pattern = '9[0-9]{8}';
            input.maxLength = 9;
            input.dataset.patternMessage = 'El teléfono debe tener 9 dígitos y comenzar con 9.';
            input.dataset.requiredMessage = 'El teléfono es obligatorio.';
        } else {
            input.type = 'email';
            input.maxLength = 254;
            input.dataset.typeMessage = 'Ingresa una dirección de correo electrónico válida.';
            input.dataset.requiredMessage = 'El correo electrónico es obligatorio.';
        }

        const remove = document.createElement('button');
        remove.type = 'button';
        remove.className = 'button secondary remove-field';
        remove.dataset.removeField = '';
        remove.textContent = 'Quitar';
        remove.setAttribute('aria-label', `Quitar ${field === 'phones' ? 'teléfono' : 'correo electrónico'}`);

        item.append(input, remove);
        list.appendChild(item);
        input.focus();
        updateControl(form, input);
        updateGroup(form, list);
    }

    function initializeContactPhoto(form) {
        const photo = form.querySelector('input[type="file"][data-photo-validation]');
        if (!photo) {
            return;
        }

        photo.addEventListener('change', async function () {
            photo.dataset.validationTouched = 'true';
            photo.dataset.photoError = '';
            const file = photo.files[0];
            if (!file) {
                updateControl(form, photo);
                return;
            }
            if (file.size > 2 * 1024 * 1024) {
                photo.dataset.photoError = 'La fotografía no puede superar los 2 MB.';
                updateControl(form, photo);
                return;
            }
            const extension = file.name.split('.').pop().toLowerCase();
            const mediaType = file.type.toLowerCase();
            if (!['jpg', 'jpeg', 'png', 'webp'].includes(extension)
                    || (mediaType && !['image/jpeg', 'image/png', 'image/webp'].includes(mediaType))) {
                photo.dataset.photoError = 'Selecciona una imagen JPG, PNG o WebP válida.';
                updateControl(form, photo);
                return;
            }
            if (typeof createImageBitmap === 'function') {
                try {
                    const image = await createImageBitmap(file);
                    if (photo.files[0] !== file) {
                        image.close();
                        return;
                    }
                    const exceedsDimensions = image.width > 4096 || image.height > 4096;
                    image.close();
                    if (exceedsDimensions) {
                        photo.dataset.photoError = 'La fotografía no puede superar 4096 x 4096 píxeles.';
                    }
                } catch {
                    photo.dataset.photoError = 'Selecciona una imagen JPG, PNG o WebP válida.';
                }
            }
            updateControl(form, photo);
        });
    }

    forms.forEach(form => {
        form.addEventListener('input', function (event) {
            const control = event.target;
            if (!(control instanceof HTMLInputElement
                    || control instanceof HTMLSelectElement
                    || control instanceof HTMLTextAreaElement)) {
                return;
            }
            control.dataset.validationTouched = 'true';
            form.querySelectorAll('[data-clear-on-input]').forEach(message => {
                message.hidden = true;
            });
            updateControl(form, control);
            const list = control.closest('[data-validation-list]');
            if (list) {
                updateGroup(form, list);
            }
        });

        form.addEventListener('change', function (event) {
            const control = event.target;
            if (control instanceof HTMLInputElement
                    || control instanceof HTMLSelectElement
                    || control instanceof HTMLTextAreaElement) {
                control.dataset.validationTouched = 'true';
                form.querySelectorAll('[data-clear-on-input]').forEach(message => {
                    message.hidden = true;
                });
                updateControl(form, control);
                const list = control.closest('[data-validation-list]');
                if (list) {
                    updateGroup(form, list);
                }
            }
        });

        form.addEventListener('click', function (event) {
            const addButton = event.target.closest('[data-add-field]');
            if (addButton) {
                addListItem(form, form.querySelector(`[data-validation-list="${addButton.dataset.addField}"]`));
                return;
            }
            const removeButton = event.target.closest('[data-remove-field]');
            if (removeButton) {
                const list = removeButton.closest('[data-validation-list]');
                const item = removeButton.closest('[data-validation-item]');
                if (list && item) {
                    item.remove();
                    updateGroup(form, list);
                }
            }
        });

        form.addEventListener('focusout', function (event) {
            const control = event.target;
            if (control instanceof HTMLInputElement
                    || control instanceof HTMLSelectElement
                    || control instanceof HTMLTextAreaElement) {
                control.dataset.validationTouched = 'true';
                updateControl(form, control);
                const list = control.closest('[data-validation-list]');
                if (list) {
                    updateGroup(form, list);
                }
            }
        });

        form.addEventListener('submit', function (event) {
            if (!validateForm(form, true)) {
                event.preventDefault();
                const invalid = form.querySelector('[aria-invalid="true"]');
                if (invalid) {
                    invalid.focus();
                } else {
                    const groupError = form.querySelector('[data-validation-group-error]:not([hidden])');
                    if (groupError) {
                        form.querySelector(`[data-add-field="${groupError.dataset.validationGroupError}"]`)?.focus();
                    }
                }
            }
        });

        form.querySelectorAll('[data-validation-list]').forEach(list => {
            list.querySelectorAll('input').forEach(input => {
                input.dataset.validationField = list.dataset.validationList;
            });
        });
        initializeContactPhoto(form);
    });
})();
