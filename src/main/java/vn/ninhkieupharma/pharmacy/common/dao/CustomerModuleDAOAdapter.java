package vn.ninhkieupharma.pharmacy.common.dao;

import vn.ninhkieupharma.pharmacy.common.model.ModuleRow;

import java.util.List;
import java.util.UUID;

public final class CustomerModuleDAOAdapter implements FeatureModuleDAO {
    private static final String MODULE_ID = "UC-16";
    private final FeatureModuleDAO relationalDAO;

    public CustomerModuleDAOAdapter(FeatureModuleDAO relationalDAO) {
        this.relationalDAO = relationalDAO;
    }

    @Override
    public List<ModuleRow> findAll(String moduleId) {
        requireCustomerModule(moduleId);
        return relationalDAO.findAll(MODULE_ID);
    }

    @Override
    public void replaceAll(String moduleId, List<List<String>> values) {
        requireCustomerModule(moduleId);
        throw new UnsupportedOperationException("Bulk replacement is not supported for customer records.");
    }

    @Override
    public ModuleRow create(String moduleId, List<String> values) {
        requireCustomerModule(moduleId);
        return relationalDAO.create(MODULE_ID, values);
    }

    @Override
    public ModuleRow update(String moduleId, UUID rowId, List<String> values) {
        requireCustomerModule(moduleId);
        return relationalDAO.update(MODULE_ID, rowId, values);
    }

    @Override
    public void delete(String moduleId, UUID rowId) {
        requireCustomerModule(moduleId);
        relationalDAO.delete(MODULE_ID, rowId);
    }

    private void requireCustomerModule(String moduleId) {
        if (!MODULE_ID.equals(moduleId)) {
            throw new IllegalArgumentException("Customer DAO adapter only supports " + MODULE_ID + ".");
        }
    }
}
