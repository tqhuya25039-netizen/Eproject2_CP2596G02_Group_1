package vn.ninhkieupharma.pharmacy.common.service;

import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LocalizationTest {
    @Test
    void dashboardNavigationIsLocalizedInEnglish() {
        boolean originalLanguage = Localization.isEnglish();
        try {
            if (!originalLanguage) {
                Localization.toggleLanguage();
            }
            assertEquals("Dashboard", Localization.text("Tổng quan"));
        } finally {
            if (Localization.isEnglish() != originalLanguage) {
                Localization.toggleLanguage();
            }
        }
    }

    @Test
    void goodsReceiptLineDescriptionIsLocalizedWithoutReceiptWording() {
        String vietnamese = "Mỗi dòng hàng ghi nhận sản phẩm, mã lô, hạn sử dụng, vị trí lưu kho, số lượng và giá nhập.";
        boolean originalLanguage = Localization.isEnglish();
        try {
            if (originalLanguage) {
                Localization.toggleLanguage();
            }
            assertEquals(vietnamese, Localization.text(vietnamese));
            Localization.toggleLanguage();
            assertEquals("Each line records a product, batch, expiry date, storage location, quantity, and unit cost.",
                    Localization.text(vietnamese));
        } finally {
            if (Localization.isEnglish() != originalLanguage) {
                Localization.toggleLanguage();
            }
        }
    }

    @Test
    void goodsReceiptDetailLabelsAreLocalizedInEnglish() {
        boolean originalLanguage = Localization.isEnglish();
        try {
            if (!originalLanguage) {
                Localization.toggleLanguage();
            }
            assertEquals("View Batches", Localization.text("Xem lô hàng"));
            assertEquals("Received Batch Details", Localization.text("Chi tiết lô hàng nhập"));
            assertEquals("Goods Receipt", Localization.text("Phiếu nhập"));
            assertEquals("This receipt has no batches.", Localization.text("Phiếu nhập này chưa có lô hàng."));
            assertEquals("No Expiry Date", Localization.text("Chưa có hạn sử dụng"));
        } finally {
            if (Localization.isEnglish() != originalLanguage) {
                Localization.toggleLanguage();
            }
        }
    }

    @Test
    void productAndSupplierModuleMetadataIsLocalizedInEnglish() {
        boolean originalLanguage = Localization.isEnglish();
        try {
            if (!originalLanguage) {
                Localization.toggleLanguage();
            }
            ModuleCatalog.MODULES.stream()
                    .filter(module -> Set.of("UC-07", "UC-08", "UC-09", "UC-10", "UC-11").contains(module.id()))
                    .map(Localization::localize)
                    .flatMap(module -> Stream.of(
                            Stream.of(module.title(), module.group(), module.description(), module.actionLabel()),
                            module.columns().stream(), module.formFields().stream()).flatMap(stream -> stream))
                    .forEach(label -> assertTrue(label.matches("\\p{ASCII}*"), () -> "Untranslated label: " + label));
            assertEquals("Period", Localization.text("Kỳ"));
            assertEquals("Group By", Localization.text("Gộp theo"));
            assertEquals("High", Localization.text("Cao"));
            assertEquals("Cannot delete this category because products or other records still reference it.",
                    Localization.text("Không thể xóa danh mục vì còn sản phẩm hoặc dữ liệu khác đang tham chiếu."));
            assertEquals("Selling price cannot be negative.", Localization.text("Giá bán không được âm."));
            assertEquals("Enter a valid selling price (e.g., 25.00 USD).",
                    Localization.text("Giá bán phải là số hợp lệ (ví dụ: 25.00 USD)."));
            assertEquals("Selling price exceeds the allowed limit.",
                    Localization.text("Giá bán vượt quá giới hạn cho phép."));
            assertEquals("Minimum age must be a whole number from 0 to 120.",
                    Localization.text("Tuổi tối thiểu phải là số nguyên từ 0 đến 120."));
        } finally {
            if (Localization.isEnglish() != originalLanguage) {
                Localization.toggleLanguage();
            }
        }
    }

    @Test
    void warehouseModulesAndWorkflowMessagesAreLocalizedInEnglish() {
        boolean originalLanguage = Localization.isEnglish();
        try {
            if (!originalLanguage) {
                Localization.toggleLanguage();
            }
            ModuleCatalog.MODULES.stream()
                    .filter(module -> Set.of("UC-12", "UC-13", "UC-14", "UC-15").contains(module.id()))
                    .map(Localization::localize)
                    .flatMap(module -> Stream.of(
                            Stream.of(module.title(), module.group(), module.description(), module.actionLabel()),
                            module.columns().stream(), module.formFields().stream()).flatMap(stream -> stream))
                    .forEach(label -> assertTrue(label.matches("\\p{ASCII}*"), () -> "Untranslated label: " + label));
            assertEquals("Supplier Invoice No. / Notes", Localization.text("Số hóa đơn NCC / Ghi chú"));
            assertEquals("Create Storage Location", Localization.text("Tạo vị trí kho"));
            assertEquals("Stocktake Details", Localization.text("Chi tiết kiểm kê"));
            assertEquals("Goods Receipt PN-123", Localization.inventoryMovementNoteText("Nhập hàng PN-123"));
            assertEquals("Stocktake adjustment KK-3",
                    Localization.inventoryMovementNoteText("Điều chỉnh từ phiên KK-3"));
            assertEquals("Damaged stock recorded", Localization.inventoryMovementNoteText("Ghi nhận hư hỏng"));
            assertEquals("Confirming this receipt updates inventory. It cannot be edited or deleted afterward.",
                    Localization.text("Xác nhận phiếu sẽ cập nhật tồn kho. Sau khi xác nhận, không thể sửa hoặc xóa phiếu."));
            assertEquals("The draft receipt and its line items will be permanently deleted. Inventory will not change.",
                    Localization.text("Phiếu nháp và các dòng hàng sẽ bị xóa vĩnh viễn. Tồn kho không thay đổi."));
            assertEquals("The draft stocktake session and its count entries will be permanently deleted. Inventory will not change.",
                    Localization.text("Phiên kiểm kê nháp và các dòng kiểm kê sẽ bị xóa vĩnh viễn. Tồn kho không thay đổi."));
            assertEquals("Editing an unconfirmed receipt does not change inventory.",
                    Localization.text("Chỉnh sửa phiếu chưa xác nhận; tồn kho vẫn chưa thay đổi."));
            assertEquals("Edit Stocktake Session", Localization.text("Sửa phiên kiểm kê"));
            assertEquals("Editing an unconfirmed session does not change inventory.",
                    Localization.text("Chỉnh sửa phiên chưa xác nhận; tồn kho vẫn chưa thay đổi."));
            assertEquals("Quantity must be a valid number.",
                    Localization.text("Số lượng") + Localization.text(" phải là số hợp lệ."));
        } finally {
            if (Localization.isEnglish() != originalLanguage) {
                Localization.toggleLanguage();
            }
        }
    }

    @Test
    void salesModuleMetadataAndStandardSaleValuesAreAvailableInEnglish() {
        boolean originalLanguage = Localization.isEnglish();
        if (!originalLanguage) {
            Localization.toggleLanguage();
        }
        try {
            ModuleCatalog.MODULES.stream()
                    .filter(module -> Set.of("UC-16", "UC-17", "UC-18", "UC-19").contains(module.id()))
                    .map(Localization::localize)
                    .flatMap(module -> Stream.of(
                            Stream.of(module.title(), module.group(), module.description(), module.actionLabel()),
                            module.columns().stream(), module.formFields().stream()).flatMap(stream -> stream))
                    .forEach(label -> assertTrue(label.matches("\\p{ASCII}*"), () -> "Untranslated label: " + label));
            assertEquals("Could not save the pending order.", Localization.text("Không thể lưu đơn bán hàng đang chờ."));
            assertEquals("Pending", Localization.saleStatusText("PENDING"));
            assertEquals("Voided", Localization.saleStatusText("VOIDED"));
            assertEquals("Blister Pack", Localization.saleUnitText("vi"));
            assertEquals("Box", Localization.saleUnitText("hộp"));
        } finally {
            if (Localization.isEnglish() != originalLanguage) {
                Localization.toggleLanguage();
            }
        }
    }

    @Test
    void staffWorkspaceMessagesAreAvailableInEnglish() {
        boolean originalLanguage = Localization.isEnglish();
        if (!originalLanguage) {
            Localization.toggleLanguage();
        }
        try {
            ModuleCatalog.MODULES.stream()
                    .filter(module -> Set.of("UC-01", "UC-02", "UC-03", "UC-04", "UC-05", "UC-06").contains(module.id()))
                    .map(Localization::localize)
                    .flatMap(module -> Stream.of(
                            Stream.of(module.title(), module.group(), module.description(), module.actionLabel()),
                            module.columns().stream(), module.formFields().stream()).flatMap(stream -> stream))
                    .forEach(label -> assertTrue(!label.matches(".*[À-ỹ].*"), () -> "Untranslated label: " + label));
            assertEquals("Employee Workspace",
                    Localization.text("Không gian làm việc của nhân viên"));
            assertEquals("Work Functions", Localization.text("Chức năng công việc"));
            assertEquals("Staff Account", Localization.text("Tài khoản nhân viên"));
            assertEquals("Access Denied", Localization.text("Không đủ quyền truy cập"));
            assertEquals("This screen is currently read-only. Write operations require related information to preserve data integrity.",
                    Localization.text("Màn hình này hiện chỉ đọc. Thao tác ghi cần thêm thông tin liên quan để bảo toàn dữ liệu."));
        } finally {
            if (Localization.isEnglish() != originalLanguage) {
                Localization.toggleLanguage();
            }
        }
    }

    @Test
    void salesAndTopbarLabelsUseTheSameEnglishLocale() {
        boolean originalLanguage = Localization.isEnglish();
        if (!originalLanguage) {
            Localization.toggleLanguage();
        }
        try {
            assertEquals("Average Order Value", Localization.text("Giá trị trung bình"));
            assertEquals("Invoice Count", Localization.text("Số lượng hóa đơn"));
            assertEquals("Archived · Sales Restricted", Localization.text("Đã lưu trữ · hạn chế bán"));
            assertEquals("Pending", Localization.text("Đang chờ"));
            assertEquals("Completed", Localization.text("Hoàn tất"));
            assertEquals("Voided", Localization.text("Đã hủy"));
        } finally {
            if (Localization.isEnglish() != originalLanguage) {
                Localization.toggleLanguage();
            }
        }
    }

    @Test
    void productRowsUseEnglishCatalogValues() {
        boolean originalLanguage = Localization.isEnglish();
        if (!originalLanguage) {
            Localization.toggleLanguage();
        }
        try {
            assertEquals("Pain Relief Medicine", Localization.productText("Thuốc giảm đau"));
            assertEquals("Medical Supplies", Localization.productText("Vật tư y tế"));
            assertEquals("Blister Pack", Localization.productText("Vỉ"));
            assertEquals("Tablet", Localization.productText("Viên nén"));
            assertEquals("Tablet", Localization.productText("Vien nen"));
            assertEquals("Capsule", Localization.productText("Vien nang"));
            assertEquals("Soft Capsule", Localization.productText("Vien nang mem"));
            assertEquals("Solution", Localization.productText("Dung dich"));
            assertEquals("Medical Device", Localization.productText("Thiet bi y te"));
            assertEquals("Medical devices", Localization.productText("Dung cu y te"));
            assertEquals("Mother and baby products", Localization.productText("San pham me va be"));
            assertEquals("Choose or search for a category.", Localization.text("Chọn hoặc tìm danh mục"));
            assertEquals("Choose or search for a supplier.", Localization.text("Chọn hoặc tìm nhà cung cấp"));
            assertEquals("Blister Pack", Localization.productText("vi"));
            assertEquals("Box", Localization.productText("hop"));
            assertEquals("Bottle", Localization.productText("chai"));
            assertEquals("Set", Localization.productText("bo"));
            assertEquals("Yes", Localization.productText("Yes"));
            assertEquals("No", Localization.productText("No"));
            assertEquals("Active", Localization.productText("ACTIVE"));
            assertEquals("Inactive", Localization.productText("INACTIVE"));
        } finally {
            if (Localization.isEnglish() != originalLanguage) {
                Localization.toggleLanguage();
            }
        }
    }
}
