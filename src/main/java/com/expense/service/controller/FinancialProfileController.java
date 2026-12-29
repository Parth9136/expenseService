package com.expense.service.controller;

import com.expense.service.dto.FinancialProfileDto;
import com.expense.service.service.FinancialProfileService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/expense/v1/profile")
public class FinancialProfileController {

    private final FinancialProfileService profileService;

    public FinancialProfileController(FinancialProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping
    public ResponseEntity<FinancialProfileDto> getProfile(@RequestParam("user_id") String userId) {
        try {
            FinancialProfileDto dto = profileService.getProfile(userId);
            if (dto == null) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
            return new ResponseEntity<>(dto, HttpStatus.OK);
        } catch (Exception ex) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping
    public ResponseEntity<FinancialProfileDto> saveProfile(@RequestBody FinancialProfileDto dto) {
        try {
            return new ResponseEntity<>(profileService.upsertProfile(dto), HttpStatus.OK);
        } catch (IllegalArgumentException ex) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        } catch (Exception ex) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
