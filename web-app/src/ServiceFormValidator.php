<?php

declare(strict_types=1);

final class ServiceFormValidator
{
    public static function validateService(array $input): array
    {
        $errors = [];
        $name = trim((string) ($input['name'] ?? ''));
        $basePriceRaw = trim((string) ($input['base_price'] ?? ''));
        $baseCostRaw = trim((string) ($input['base_cost'] ?? ''));

        if ($name === '' || mb_strlen($name) < 2 || mb_strlen($name) > 100) {
            $errors['name'] = 'Service name must be 2 to 100 characters.';
        }

        $basePrice = self::moneyValue($basePriceRaw);
        if ($basePrice === null || $basePrice <= 0) {
            $errors['base_price'] = 'Base price must be greater than zero with at most 2 decimal places.';
        }

        $baseCost = self::moneyValue($baseCostRaw);
        if ($baseCost === null) {
            $errors['base_cost'] = 'Base cost must be zero or greater with at most 2 decimal places.';
        }

        return [
            'errors' => $errors,
            'data' => [
                'name' => $name,
                'base_price' => $basePrice,
                'base_cost' => $baseCost,
            ],
        ];
    }

    public static function validateOption(array $input): array
    {
        $errors = [];
        $serviceId = filter_var($input['service_id'] ?? null, FILTER_VALIDATE_INT);
        $optionType = strtoupper(trim((string) ($input['option_type'] ?? '')));
        $name = trim((string) ($input['name'] ?? ''));
        $addPriceRaw = trim((string) ($input['add_price'] ?? ''));
        $addCostRaw = trim((string) ($input['add_cost'] ?? ''));

        if ($serviceId === false || $serviceId === null || $serviceId < 1) {
            $errors['service_id'] = 'Choose a valid service.';
        }
        if (!in_array($optionType, OrderRepository::OPTION_TYPES, true)) {
            $errors['option_type'] = 'Choose SIZE, MATERIAL, or PRINT_TYPE.';
        }
        if ($name === '' || mb_strlen($name) > 50) {
            $errors['name'] = 'Option name is required and must be at most 50 characters.';
        }

        $addPrice = self::moneyValue($addPriceRaw);
        if ($addPrice === null) {
            $errors['add_price'] = 'Additional price must be zero or greater with at most 2 decimal places.';
        }

        $addCost = self::moneyValue($addCostRaw);
        if ($addCost === null) {
            $errors['add_cost'] = 'Additional cost must be zero or greater with at most 2 decimal places.';
        }

        return [
            'errors' => $errors,
            'data' => [
                'service_id' => $serviceId === false ? null : $serviceId,
                'option_type' => $optionType,
                'name' => $name,
                'add_price' => $addPrice,
                'add_cost' => $addCost,
            ],
        ];
    }

    private static function moneyValue(string $raw): ?float
    {
        if (!preg_match('/^\d+(\.\d{1,2})?$/', $raw)) {
            return null;
        }
        return round((float) $raw, 2);
    }
}
