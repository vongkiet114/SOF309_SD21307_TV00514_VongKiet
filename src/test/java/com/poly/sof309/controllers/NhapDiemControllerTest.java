package com.poly.sof309.controllers;

import Models.DiemSo;
import Models.LopHocPhan;
import Models.SinhVien;
import Models.ThanhPhanDiem;
import Repository.DiemRepository;
import Repository.LopHocPhanRepository;
import Repository.SinhVienRepository;
import Repository.ThanhPhanDiemRepository;
import Services.AcademicException;
import Services.NhapDiemService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * =========================================================================
 * [Y3] UNIT TEST NHẬP ĐIỂM (NHAPDIEMSERVICE)
 * Sinh viên: Vòng Kiệt - MSSV: TV00514 - Lớp: SD21307
 * Bao gồm các ca kiểm thử:
 * - TC_DIEM_01: Lưu điểm hợp lệ tại các giá trị biên 0.00 và 10.00
 * - TC_DIEM_02: Chặn điểm ngoài [0, 10] hoặc quá 2 chữ số thập phân (@ParameterizedTest)
 * - TC_DIEM_03: Chặn giảng viên nhập/xem điểm lớp học phần không phụ trách (FORBIDDEN)
 * =========================================================================
 */
public class NhapDiemControllerTest {

    private NhapDiemService nhapDiemService;
    private MockDiemRepository diemRepo;
    private MockLopHocPhanRepository lhpRepo;
    private MockSinhVienRepository svRepo;
    private MockThanhPhanDiemRepository tpdRepo;

    private static final int TEACHER_ID = 10;
    private static final int SECTION_ID = 100;

    @BeforeEach
    void setUp() {
        diemRepo = new MockDiemRepository();
        lhpRepo = new MockLopHocPhanRepository();
        svRepo = new MockSinhVienRepository();
        tpdRepo = new MockThanhPhanDiemRepository();

        // Giả lập giảng viên phụ trách lớp học phần 100
        diemRepo.assignedSections.put(TEACHER_ID + "_" + SECTION_ID, true);

        LopHocPhan lhp = new LopHocPhan();
        lhp.setMaLophocphan(SECTION_ID);
        lhp.setMaMonhoc(1);
        lhpRepo.sections.put(SECTION_ID, lhp);

        nhapDiemService = new NhapDiemService(lhpRepo, svRepo, tpdRepo, diemRepo);
    }

    // =====================================================================
    // 1. TC_DIEM_01: LƯU ĐIỂM BIÊN HỢP LỆ (0.00, 10.00, 8.75)
    // =====================================================================

    @Test
    @DisplayName("TC_DIEM_01: Lưu điểm biên 0.00 và 10.00 thành công")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void testSaveDiemBoundary_0va10_Success() {
        List<DiemSo> scores = new ArrayList<>();
        scores.add(createScore(1, 1, new BigDecimal("0.00")));
        scores.add(createScore(2, 1, new BigDecimal("10.00")));
        scores.add(createScore(3, 1, new BigDecimal("8.75")));
        scores.add(createScore(4, 1, null)); // Null là xóa điểm, hợp lệ

        assertDoesNotThrow(() -> nhapDiemService.saveDiem(TEACHER_ID, SECTION_ID, scores),
                "Lưu điểm tại biên 0.00, 10.00 và giá trị hợp lệ không được ném ngoại lệ");
        assertEquals(4, diemRepo.savedBatch.size());
    }

    // =====================================================================
    // 2. TC_DIEM_02: CHẶN ĐIỂM NGOÀI [0, 10] HOẶC QUÁ 2 CHỮ SỐ THẬP PHÂN
    // =====================================================================

    @ParameterizedTest
    @ValueSource(strings = {"-0.01", "-1.0", "10.01", "15.0", "8.125", "9.999"})
    @DisplayName("TC_DIEM_02: Từ chối điểm vi phạm ràng buộc miền giá trị hoặc số thập phân")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void testSaveDiem_InvalidScoreOrScale_ThrowsException(String invalidScoreStr) {
        BigDecimal invalidScore = new BigDecimal(invalidScoreStr);
        List<DiemSo> scores = Collections.singletonList(createScore(1, 1, invalidScore));

        AcademicException ex = assertThrows(AcademicException.class,
                () -> nhapDiemService.saveDiem(TEACHER_ID, SECTION_ID, scores));

        assertEquals(AcademicException.Code.INVALID_INPUT, ex.getCode());
        assertTrue(ex.getMessage().contains("Điểm phải từ 0 đến 10 và có tối đa hai chữ số thập phân"));
    }

    // =====================================================================
    // 3. TC_DIEM_03: CHẶN GIẢNG VIÊN KHÔNG PHỤ TRÁCH LỚP HỌC PHẦN
    // =====================================================================

    @Test
    @DisplayName("TC_DIEM_03a: Chặn giảng viên nhập điểm lớp học phần người khác")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void testSaveDiem_TeacherNotAssigned_ThrowsForbidden() {
        int unauthorizedTeacherId = 999;
        List<DiemSo> scores = Collections.singletonList(createScore(1, 1, new BigDecimal("8.00")));

        AcademicException ex = assertThrows(AcademicException.class,
                () -> nhapDiemService.saveDiem(unauthorizedTeacherId, SECTION_ID, scores));

        assertEquals(AcademicException.Code.FORBIDDEN, ex.getCode());
        assertTrue(ex.getMessage().contains("Bạn không được nhập điểm"));
    }

    @Test
    @DisplayName("TC_DIEM_03b: Chặn giảng viên xem bảng điểm lớp học phần người khác")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void testGetNhapDiemData_TeacherNotAssigned_ThrowsForbidden() {
        int unauthorizedTeacherId = 999;

        AcademicException ex = assertThrows(AcademicException.class,
                () -> nhapDiemService.getNhapDiemData(unauthorizedTeacherId, SECTION_ID));

        assertEquals(AcademicException.Code.FORBIDDEN, ex.getCode());
        assertTrue(ex.getMessage().contains("Bạn không được xem bảng điểm"));
    }

    // =====================================================================
    // 4. KIỂM THỬ NGOẠI LỆ DỮ LIỆU ĐẦU VÀO KHÁC
    // =====================================================================

    @Test
    @DisplayName("Chặn lưu khi danh sách điểm rỗng hoặc null")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void testSaveDiem_EmptyList_ThrowsException() {
        AcademicException ex1 = assertThrows(AcademicException.class,
                () -> nhapDiemService.saveDiem(TEACHER_ID, SECTION_ID, null));
        assertEquals(AcademicException.Code.INVALID_INPUT, ex1.getCode());

        AcademicException ex2 = assertThrows(AcademicException.class,
                () -> nhapDiemService.saveDiem(TEACHER_ID, SECTION_ID, Collections.emptyList()));
        assertEquals(AcademicException.Code.INVALID_INPUT, ex2.getCode());
    }

    @Test
    @DisplayName("Chặn khi có cặp sinh viên và thành phần điểm bị lặp trong batch")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void testSaveDiem_DuplicatePair_ThrowsException() {
        List<DiemSo> scores = new ArrayList<>();
        scores.add(createScore(1, 1, new BigDecimal("7.50")));
        scores.add(createScore(1, 1, new BigDecimal("8.00"))); // Cùng SV 1, cùng cột điểm 1

        AcademicException ex = assertThrows(AcademicException.class,
                () -> nhapDiemService.saveDiem(TEACHER_ID, SECTION_ID, scores));

        assertEquals(AcademicException.Code.INVALID_INPUT, ex.getCode());
        assertTrue(ex.getMessage().contains("Cặp sinh viên và thành phần điểm bị lặp"));
    }

    // =====================================================================
    // HELPER & MOCK REPOSITORIES
    // =====================================================================

    private DiemSo createScore(int membershipId, int componentId, BigDecimal score) {
        DiemSo d = new DiemSo();
        d.setMaDanhsach(membershipId);
        d.setMaThanhphan(componentId);
        d.setGiaTriDiem(score);
        return d;
    }

    private static class MockDiemRepository extends DiemRepository {
        Map<String, Boolean> assignedSections = new HashMap<>();
        List<DiemSo> savedBatch = new ArrayList<>();

        @Override
        public boolean isSectionOwned(int teacherId, int sectionId) {
            return assignedSections.getOrDefault(teacherId + "_" + sectionId, false);
        }

        @Override
        public BatchResult saveBatch(int teacherId, int sectionId, List<DiemSo> diemSoList) {
            if (!isSectionOwned(teacherId, sectionId)) {
                return BatchResult.SECTION_NOT_OWNED;
            }
            savedBatch.clear();
            savedBatch.addAll(diemSoList);
            return BatchResult.SAVED;
        }

        @Override
        public Map<Integer, List<DiemSo>> findByMaLopHocPhan(int maLophocphan) {
            return new HashMap<>();
        }
    }

    private static class MockLopHocPhanRepository extends LopHocPhanRepository {
        Map<Integer, LopHocPhan> sections = new HashMap<>();

        @Override
        public LopHocPhan findById(int id) {
            return sections.get(id);
        }
    }

    private static class MockSinhVienRepository extends SinhVienRepository {
        @Override
        public List<SinhVien> findByLopHocPhan(int sectionId) {
            return new ArrayList<>();
        }
    }

    private static class MockThanhPhanDiemRepository extends ThanhPhanDiemRepository {
        @Override
        public List<ThanhPhanDiem> findByMaMonHoc(int maMonHoc) {
            return new ArrayList<>();
        }
    }
}
