package com.joysistvi.printingapp.service;

import com.joysistvi.printingapp.model.Service;
import com.joysistvi.printingapp.model.ServiceOption;
import java.math.BigDecimal;
import java.util.List;

/**
 * Business rules for printing services and their options.
 */
public interface CatalogService {

    boolean addService(String name, BigDecimal basePrice, BigDecimal baseCost);

    boolean updateService(int id, String name, BigDecimal basePrice, BigDecimal baseCost);

    boolean archiveService(int id);

    boolean restoreService(int id);

    boolean deleteService(int id);

    Service findServiceById(int id);

    List<Service> getActiveServices();

    List<Service> getArchivedServices();

    boolean addOption(int serviceId, String optionType, String name, BigDecimal addPrice, BigDecimal addCost);

    boolean updateOption(int optionId, String optionType, String name, BigDecimal addPrice, BigDecimal addCost);

    boolean archiveOption(int optionId);

    boolean restoreOption(int optionId);

    boolean deleteOption(int optionId);

    ServiceOption findOptionById(int optionId);

    List<ServiceOption> getOptionsForService(int serviceId, boolean includeArchived);

    List<ServiceOption> getActiveOptions(int serviceId, String optionType);

    boolean isValidOptionCombination(Service service, ServiceOption size,
            ServiceOption material, ServiceOption printType);

    BigDecimal computeUnitPrice(Service service, ServiceOption size,
            ServiceOption material, ServiceOption printType);

    BigDecimal computeUnitCost(Service service, ServiceOption size,
            ServiceOption material, ServiceOption printType);
}
