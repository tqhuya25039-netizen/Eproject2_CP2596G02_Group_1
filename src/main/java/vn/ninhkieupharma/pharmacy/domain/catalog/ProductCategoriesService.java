package vn.ninhkieupharma.pharmacy.domain.catalog;

import vn.ninhkieupharma.pharmacy.common.dao.FeatureModuleDAO;
import vn.ninhkieupharma.pharmacy.common.model.ModuleDefinition;
import vn.ninhkieupharma.pharmacy.common.model.ModuleRow;
import vn.ninhkieupharma.pharmacy.common.service.AbstractFeatureModuleService;
import vn.ninhkieupharma.pharmacy.common.service.Localization;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public final class ProductCategoriesService extends AbstractFeatureModuleService {
    private final FeatureModuleDAO repository;

    public ProductCategoriesService(FeatureModuleDAO repository) {
        super(repository, Set.of("UC-07"));
        this.repository = repository;
    }

    @Override
    public ModuleRow create(ModuleDefinition module, List<String> values) {
        if (!supports(module) || values.size() != 3) {
            return super.create(module, values);
        }
        requireUniqueName(values, null);
        return super.create(module, values);
    }

    @Override
    public ModuleRow update(ModuleDefinition module, UUID rowId, List<String> values) {
        if (!supports(module) || values.size() != 3) {
            return super.update(module, rowId, values);
        }
        requireUniqueName(values, rowId);
        return super.update(module, rowId, values);
    }

    public boolean nameExists(String name, UUID excludedId) {
        if (name == null || name.isBlank()) {
            return false;
        }
        String candidate = normalizeName(name);
        return repository.findAll("UC-07").stream()
                .anyMatch(row -> !row.id().equals(excludedId)
                        && !row.values().isEmpty()
                        && normalizeName(row.values().get(0)).equals(candidate));
    }

    private void requireUniqueName(List<String> values, UUID excludedId) {
        if (values.isEmpty() || values.get(0) == null || values.get(0).isBlank()) {
            return;
        }
        if (nameExists(values.get(0), excludedId)) {
            throw new IllegalArgumentException(Localization.text("Tên danh mục này đã tồn tại."));
        }
    }

    private String normalizeName(String name) {
        return Normalizer.normalize(name.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .replace('đ', 'd')
                .replace('Đ', 'D')
                .toLowerCase(Locale.ROOT);
    }
}
