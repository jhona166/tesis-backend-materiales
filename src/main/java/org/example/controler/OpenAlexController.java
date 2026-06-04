package org.example.controler;

import org.example.service.OpenAlexImportService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/openalex")
public class OpenAlexController {

    private final OpenAlexImportService openAlexImportService;

    public OpenAlexController(OpenAlexImportService openAlexImportService) {
        this.openAlexImportService = openAlexImportService;
    }

    @GetMapping("/cards-paged")
    public Map<String, Object> verCardsPaginadas(
            @RequestParam String q,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int perPage,
            @RequestParam(required = false) Integer fromYear,
            @RequestParam(required = false) Integer toYear,
            @RequestParam(required = false) Boolean openAccess,
            @RequestParam(required = false) Boolean onlyPdf,
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "relevance") String sort
    ) {
        int safePage = Math.max(1, page);
        int safePerPage = 20; // fijo en 20 x page
        int maxPages = 5;     // 100 total

        if (safePage > maxPages) {
            safePage = maxPages;
        }

        return openAlexImportService.buscarInteligente(
                q, safePage, safePerPage, fromYear, toYear, openAccess, onlyPdf, type, sort
        );
    }
}