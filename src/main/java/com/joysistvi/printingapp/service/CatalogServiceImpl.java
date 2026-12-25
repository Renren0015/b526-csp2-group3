package com.joysistvi.printingapp.service;

import com.joysistvi.printingapp.model.Service;
import com.joysistvi.printingapp.model.ServiceOption;
import com.joysistvi.printingapp.repository.ServiceRepository;
import java.math.BigDecimal;
import java.util.List;

/**
 * Implements validation and calculations for services and service options.
 */
public class CatalogServiceImpl implements CatalogService {

    private static final BigDecimal MAX_MONEY = new BigDecimal("99999999.99");

    private final ServiceRepository serviceRepository;

    public CatalogServiceImpl(ServiceRepository serviceRepository) {
        this.serviceRepository = serviceRepository;
    }

    @Override
    public boolean addService(String name, BigDecimal basePrice, BigDecimal baseCost) {
        if (!isValidServiceInput(name, basePrice, baseCost)) {
            return false;
        }
        Service service = new Service();
        service.setName(name.trim());
        service.setBasePrice(money(basePrice));
        service.setBaseCost(money(baseCost));
        return serviceRepository.saveService(service);
    }

    @Override
    public boolean updateService(int id, String name, BigDecimal basePrice, BigDecimal baseCost) {
        Service existing = serviceRepository.findServiceById(id);
        if (existing == null || existing.isArchived()) {
            System.out.println("Validation Error: Active service not found.");
            return false;
        }
        if (!isValidServiceInput(name, basePrice, baseCost)) {
            return false;
        }
        existing.setName(name.trim());
        existing.setBasePrice(money(basePrice));
        existing.setBaseCost(money(baseCost));
        return serviceRepository.updateService(existing);
    }

    @Override
    public boolean archiveService(int id) {
        Service service = serviceRepository.findServiceById(id);
        if (service == null || service.isArchived()) {
            System.out.println("Validation Error: Active service not found.");
            return false;
        }
        return serviceRepository.archiveServiceById(id);
    }

    @Override
    public boolean restoreService(int id) {
        Service service = serviceRepository.findServiceById(id);
        if (service == null || !service.isArchived()) {
            System.out.println("Validation Error: Archived service not found.");
            return false;
        }
        return serviceRepository.restoreServiceById(id);
    }

    @Override
    public boolean deleteService(int id) {
        Service service = serviceRepository.findServiceById(id);
        if (service == null) {
            System.out.println("Validation Error: Service not found.");
            return false;
        }
        return serviceRepository.deleteServiceById(id);
    }

    @Override
    public Service findServiceById(int id) {
        return serviceRepository.findServiceById(id);
    }

    @Override
    public List<Service> getActiveServices() {
        return serviceRepository.findAllActiveServices();
    }

    @Override
    public List<Service> getArchivedServices() {
        return serviceRepository.findAllArchivedServices();
    }

    @Override
    public boolean addOption(int serviceId, String optionType, String name,
            BigDecimal addPrice, BigDecimal addCost) {
        Service service = serviceRepository.findServiceById(serviceId);
        if (service == null || service.isArchived()) {
            System.out.println("Validation Error: Active service not found.");
            return false;
        }
        if (!isValidOptionInput(optionType, name, addPrice, addCost)) {
            return false;
        }

        ServiceOption option = new ServiceOption();
        option.setServiceId(serviceId);
        option.setOptionType(normalizeOptionType(optionType));
        option.setName(name.trim());
        option.setAddPrice(money(addPrice));
        option.setAddCost(money(addCost));
        return serviceRepository.saveOption(option);
    }

    @Override
    public boolean updateOption(int optionId, String optionType, String name,
            BigDecimal addPrice, BigDecimal addCost) {
        ServiceOption existing = serviceRepository.findOptionById(optionId);
        if (existing == null || existing.isArchived()) {
            System.out.println("Validation Error: Active service option not found.");
            return false;
        }
        if (!isValidOptionInput(optionType, name, addPrice, addCost)) {
            return false;
        }
        existing.setOptionType(normalizeOptionType(optionType));
        existing.setName(name.trim());
        existing.setAddPrice(money(addPrice));
        existing.setAddCost(money(addCost));
        return serviceRepository.updateOption(existing);
    }

    @Override
    public boolean archiveOption(int optionId) {
        ServiceOption option = serviceRepository.findOptionById(optionId);
        if (option == null || option.isArchived()) {
            System.out.println("Validation Error: Active service option not found.");
            return false;
        }
        return serviceRepository.archiveOptionById(optionId);
    }

    @Override
    public boolean restoreOption(int optionId) {
        ServiceOption option = serviceRepository.findOptionById(optionId);
        if (option == null || !option.isArchived()) {
            System.out.println("Validation Error: Archived service option not found.");
            return false;
        }
        return serviceRepository.restoreOptionById(optionId);
    }

    @Override
    public boolean deleteOption(int optionId) {
        ServiceOption option = serviceRepository.findOptionById(optionId);
        if (option == null) {
            System.out.println("Validation Error: Service option not found.");
            return false;
        }
        return serviceRepository.deleteOptionById(optionId);
    }

    @Override
    public ServiceOption findOptionById(int optionId) {
        return serviceRepository.findOptionById(optionId);
    }

    @Override
    public List<ServiceOption> getOptionsForService(int serviceId, boolean includeArchived) {
        return serviceRepository.findOptionsByServiceId(serviceId, includeArchived);
    }

    @Override
    public List<ServiceOption> getActiveOptions(int serviceId, String optionType) {
        return serviceRepository.findActiveOptionsByServiceAndType(serviceId, normalizeOptionType(optionType));
    }

    @Override
    public boolean isValidOptionCombination(Service service, ServiceOption size,
            ServiceOption material, ServiceOption printType) {
        if (service == null || service.isArchived()) {
            return false;
        }
        return isMatchingOption(size, service.getId(), ServiceOption.TYPE_SIZE)
                && isMatchingOption(material, service.getId(), ServiceOption.TYPE_MATERIAL)
                && isMatchingOption(printType, service.getId(), ServiceOption.TYPE_PRINT_TYPE);
    }

    @Override
    public BigDecimal computeUnitPrice(Service service, ServiceOption size,
            ServiceOption material, ServiceOption printType) {
        return service.getBasePrice()
                .add(size.getAddPrice())
                .add(material.getAddPrice())
                .add(printType.getAddPrice())
                .setScale(2);
    }

    @Override
    public BigDecimal computeUnitCost(Service service, ServiceOption size,
            ServiceOption material, ServiceOption printType) {
        return service.getBaseCost()
                .add(size.getAddCost())
                .add(material.getAddCost())
                .add(printType.getAddCost())
                .setScale(2);
    }

    private boolean isMatchingOption(ServiceOption option, int serviceId, String expectedType) {
        return option != null
                && !option.isArchived()
                && option.getServiceId() == serviceId
                && expectedType.equals(option.getOptionType());
    }

    private boolean isValidServiceInput(String name, BigDecimal basePrice, BigDecimal baseCost) {
        if (name == null || name.trim().length() < 2 || name.trim().length() > 100) {
            System.out.println("Validation Error: Service name must be 2-100 characters.");
            return false;
        }
        if (!isPositiveMoney(basePrice) || !isNonNegativeMoney(baseCost)) {
            System.out.println("Validation Error: Base price must be greater than zero and base cost must be zero or greater, with at most 2 decimal places.");
            return false;
        }
        return true;
    }

    private boolean isValidOptionInput(String optionType, String name, BigDecimal addPrice, BigDecimal addCost) {
        String normalizedType = normalizeOptionType(optionType);
        if (!ServiceOption.TYPE_SIZE.equals(normalizedType)
                && !ServiceOption.TYPE_MATERIAL.equals(normalizedType)
                && !ServiceOption.TYPE_PRINT_TYPE.equals(normalizedType)) {
            System.out.println("Validation Error: Option type must be SIZE, MATERIAL, or PRINT_TYPE.");
            return false;
        }
        if (name == null || name.trim().isEmpty() || name.trim().length() > 50) {
            System.out.println("Validation Error: Option name must be 1-50 characters.");
            return false;
        }
        if (!isNonNegativeMoney(addPrice) || !isNonNegativeMoney(addCost)) {
            System.out.println("Validation Error: Additional price and cost must be zero or greater, with at most 2 decimal places.");
            return false;
        }
        return true;
    }

    private boolean isPositiveMoney(BigDecimal value) {
        return value != null && value.compareTo(BigDecimal.ZERO) > 0
                && value.compareTo(MAX_MONEY) <= 0 && value.scale() <= 2;
    }

    private boolean isNonNegativeMoney(BigDecimal value) {
        return value != null && value.compareTo(BigDecimal.ZERO) >= 0
                && value.compareTo(MAX_MONEY) <= 0 && value.scale() <= 2;
    }

    private BigDecimal money(BigDecimal value) {
        return value.setScale(2);
    }

    private String normalizeOptionType(String optionType) {
        return optionType == null ? "" : optionType.trim().toUpperCase().replace(' ', '_');
    }
}
