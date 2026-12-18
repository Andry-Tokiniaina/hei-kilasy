package hei.school;

import hei.school.application.CsvExportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CsvExport {

    private final CsvExportService csvExportService;

    public CsvExport(CsvExportService csvExportService) {
        this.csvExportService = csvExportService;
    }

    @GetMapping("/exports/grades.csv")
    public ResponseEntity<String> export() {
        String csv = csvExportService.export();
        return ResponseEntity.ok()
            .header("Content-Type", "text/csv; charset=UTF-8")
            .header("Content-Disposition", "attachment; filename=\"notes-kilasy.csv\"")
            .body(csv);
    }
}
