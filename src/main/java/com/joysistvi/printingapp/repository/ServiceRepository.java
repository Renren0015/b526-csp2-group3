package com.joysistvi.printingapp.repository;

import com.joysistvi.printingapp.model.Service;
import com.joysistvi.printingapp.model.ServiceOption;
import java.util.List;

/**
 * Database operations for services and their size/material/print-type options.
 */
public interface ServiceRepository {

    List<Service> findAllActiveServices();

    List<Service> findAllArchivedServices();

    Service findServiceById(int id);

    boolean saveService(Service service);

    boolean updateService(Service service);

    boolean archiveServiceById(int id);

    boolean restoreServiceById(int id);

    boolean deleteServiceById(int id);

    List<ServiceOption> findOptionsByServiceId(int serviceId, boolean includeArchived);

    List<ServiceOption> findActiveOptionsByServiceAndType(int serviceId, String optionType);

    ServiceOption findOptionById(int id);

    boolean saveOption(ServiceOption option);

    boolean updateOption(ServiceOption option);

    boolean archiveOptionById(int id);

    boolean restoreOptionById(int id);

    boolean deleteOptionById(int id);
}
