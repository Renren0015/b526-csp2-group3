<?php

declare(strict_types=1);

final class OrderFormValidator
{
    public static function validate(array $input, array $validServiceIds): array
    {
        $errors = [];

        $customerName = trim((string) ($input['customer_name'] ?? ''));
        $contactNumber = trim((string) ($input['contact_number'] ?? ''));
        $serviceId = filter_var($input['service_id'] ?? null, FILTER_VALIDATE_INT);
        $sizeOptionId = filter_var($input['size_option_id'] ?? null, FILTER_VALIDATE_INT);
        $materialOptionId = filter_var($input['material_option_id'] ?? null, FILTER_VALIDATE_INT);
        $printOptionId = filter_var($input['print_option_id'] ?? null, FILTER_VALIDATE_INT);
        $quantity = filter_var($input['quantity'] ?? null, FILTER_VALIDATE_INT);
        $downPaymentRaw = trim((string) ($input['down_payment'] ?? ''));

        if ($customerName === '') {
            $errors['customer_name'] = 'Customer name is required.';
        } elseif (mb_strlen($customerName) < 2 || mb_strlen($customerName) > 100) {
            $errors['customer_name'] = 'Customer name must be 2 to 100 characters.';
        }

        if ($contactNumber === '') {
            $errors['contact_number'] = 'Contact number is required.';
        } elseif (!preg_match('/^[0-9+\-\s()]{7,20}$/', $contactNumber)) {
            $errors['contact_number'] = 'Enter a valid contact number using digits, spaces, +, -, or parentheses.';
        }

        if ($serviceId === false || $serviceId === null || !in_array($serviceId, $validServiceIds, true)) {
            $errors['service_id'] = 'Please choose a valid printing service.';
        }
        if ($sizeOptionId === false || $sizeOptionId === null) {
            $errors['size_option_id'] = 'Please choose a size option.';
        }
        if ($materialOptionId === false || $materialOptionId === null) {
            $errors['material_option_id'] = 'Please choose a material option.';
        }
        if ($printOptionId === false || $printOptionId === null) {
            $errors['print_option_id'] = 'Please choose a print type option.';
        }

        if ($quantity === false || $quantity === null || $quantity < 1 || $quantity > 100000) {
            $errors['quantity'] = 'Quantity must be a whole number from 1 to 100000.';
        }

        $downPayment = null;
        if ($downPaymentRaw === '') {
            $errors['down_payment'] = 'Down payment is required. Enter 0 if there is no down payment.';
        } elseif (!preg_match('/^\d+(\.\d{1,2})?$/', $downPaymentRaw)) {
            $errors['down_payment'] = 'Down payment must be a valid non-negative amount with at most 2 decimal places.';
        } else {
            $downPayment = round((float) $downPaymentRaw, 2);
        }

        return [
            'errors' => $errors,
            'data' => [
                'customer_name' => $customerName,
                'contact_number' => $contactNumber,
                'service_id' => $serviceId === false ? null : $serviceId,
                'size_option_id' => $sizeOptionId === false ? null : $sizeOptionId,
                'material_option_id' => $materialOptionId === false ? null : $materialOptionId,
                'print_option_id' => $printOptionId === false ? null : $printOptionId,
                'quantity' => $quantity === false ? null : $quantity,
                'down_payment' => $downPayment,
            ],
        ];
    }
}
