package uk.co.metaenterprices.api.presentation.rest;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import uk.co.metaenterprices.api.application.CurrencyService;
import uk.co.metaenterprices.api.domain.Currency;
import uk.co.metaenterprices.api.domain.dto.CurrencyCreateDto;
import uk.co.metaenterprices.api.domain.dto.CurrencyDetailDto;
import uk.co.metaenterprices.api.domain.dto.CurrencyListDto;
import uk.co.metaenterprices.api.domain.dto.CurrencyUpdateDto;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/currencies")
public class CurrencyController {

    static final Logger log = LoggerFactory.getLogger(CurrencyController.class);
    
    private final CurrencyService currencyService;

    public CurrencyController(CurrencyService currencyService) {
        this.currencyService = currencyService;
    }

    @GetMapping
    public ResponseEntity listAll() {
        try {
            List<Currency> currencies = currencyService.findAll();
            return ResponseEntity.ok(currencies);
        } catch (Exception e) {
            String message = String.format("Error listing currencies: %s", e.getMessage());
            log.error(message);
            return ResponseEntity.internalServerError().body(message);
        }//try
    }

    @GetMapping("/{id}")
    public ResponseEntity findById(@PathVariable("id") Long id) {
        try {
            return ResponseEntity.ok(currencyService.getById(id));
        } catch (NoSuchElementException nsee) {
            String message = String.format("Error looking for currency with id %s: %s", id, nsee.getMessage());
            log.error(message);
            return ResponseEntity.status(404).body(message);
        } catch (Exception e) {
            String message = String.format("Error looking for currency with id %s: %s", id, e.getMessage());
            log.error(message);
            return ResponseEntity.internalServerError().body(message);
        }//try
    }

    @PostMapping
    public ResponseEntity<?> createCurrency(@RequestBody CurrencyCreateDto currencyCreateDto) {
        try {
            CurrencyDetailDto currencyDetailDto = currencyService.createCurrency(currencyCreateDto);
            return ResponseEntity.ok(currencyDetailDto);
        } catch (Exception e) {
            String message = String.format("Error creating currency: %s", e.getMessage());
            log.error(message);
            return ResponseEntity.internalServerError().body(message);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateCurrency(@PathVariable Long id, @RequestBody CurrencyUpdateDto currencyUpdateDto, HttpServletRequest request) {
        try {
            CurrencyDetailDto currencyDetailDto = currencyService.updateCurrency(id, currencyUpdateDto, request);
            return ResponseEntity.ok(currencyDetailDto);
        } catch (NoSuchElementException nsee) {
            String message = String.format("Currency not found with id %s: %s", id, nsee.getMessage());
            log.error(message);
            return ResponseEntity.status(404).body(message);
        } catch (Exception e) {
            String message = String.format("Error updating currency with id %s: %s", id, e.getMessage());
            log.error(message);
            return ResponseEntity.internalServerError().body(message);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCurrency(@PathVariable Long id) {
        try {
            currencyService.deleteCurrency(id);
            return ResponseEntity.noContent().build();
        } catch (NoSuchElementException nsee) {
            String message = String.format("Currency not found with id %s: %s", id, nsee.getMessage());
            log.error(message);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message);
        } catch (Exception e) {
            String message = String.format("Error deleting currency with id %s: %s", id, e.getMessage());
            log.error(message);
            return ResponseEntity.internalServerError().body(message);
        }
    }

    @GetMapping("/pageable")
    public ResponseEntity<Page<CurrencyListDto>> listAllActive(Pageable pageable) {
        try {
            Page<CurrencyListDto> activeCurrenciesPage = currencyService.findAllActiveCurrencies(pageable);
            return ResponseEntity.ok(activeCurrenciesPage);
        } catch (Exception e) {
            String message = String.format("Error listing active currencies: %s", e.getMessage());
            log.error(message);
            return ResponseEntity.internalServerError().body(null);
        }
    }

}
