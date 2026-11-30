package vn.ninhkieupharma.pharmacy.domain.hr;

import vn.ninhkieupharma.pharmacy.common.dao.FeatureModuleDAO;
import vn.ninhkieupharma.pharmacy.common.model.ModuleDefinition;
import vn.ninhkieupharma.pharmacy.common.model.ModuleRow;
import vn.ninhkieupharma.pharmacy.common.service.Localization;
import vn.ninhkieupharma.pharmacy.common.service.SingleModuleService;

import java.util.List;

public final class EmployeeAccountsService extends SingleModuleService {
    private final FeatureModuleDAO repository;

    public EmployeeAccountsService(FeatureModuleDAO repository) {
        super(repository, "UC-01");
        this.repository = repository;
    }

    @Override
    public ModuleRow create(ModuleDefinition module, List<String> values) {
        if (!supports(module)) {
            throw new IllegalArgumentException(
                    "Module is not supported by this feature service: " + module.id());
        }
        if (module.report()) {
            throw new IllegalStateException(Localization.text("Report modules are read-only."));
        }
        if (values.size() != 6) {
            throw new IllegalArgumentException(
                    Localization.text("Expected ") + 6 + Localization.text(" values."));
        }
        if (values.stream().anyMatch(value -> value == null)) {
            throw new IllegalArgumentException(Localization.text("Fields cannot be null."));
        }
        if (values.stream().allMatch(String::isBlank)) {
            throw new IllegalArgumentException(
                    Localization.text("Vui lòng nhập ít nhất một giá trị."));
        }
        return repository.create(module.id(), values);
    }
}
