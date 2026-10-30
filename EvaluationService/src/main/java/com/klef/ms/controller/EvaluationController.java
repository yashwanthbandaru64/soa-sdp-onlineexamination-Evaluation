package com.klef.ms.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.klef.ms.dto.EvaluationRequest;
import com.klef.ms.dto.EvaluationResponse;
import com.klef.ms.service.EvaluationService;

import jakarta.validation.Valid;

@RestController
@Validated
@RequestMapping("/evaluation")
public class EvaluationController {

    @Autowired
    private EvaluationService service;

    @Value("${server.port}")
    private String port;

    @GetMapping("/")
    public String home() {
        return "Evaluation Service Project";
    }

    @GetMapping("/instance")
    public String instance() {
        return "Evaluation Service instance running on port: " + port;
    }

    @PostMapping("/add")
    public ResponseEntity<EvaluationResponse> addEvaluation(
            @Valid @RequestBody EvaluationRequest request) {
        return new ResponseEntity<>(service.addEvaluation(request), HttpStatus.CREATED);
    }

    @GetMapping("/displayall")
    public ResponseEntity<List<EvaluationResponse>> displayAllEvaluations() {
        return ResponseEntity.ok(service.getAllEvaluations());
    }

    @GetMapping("/display/{id}")
    public ResponseEntity<EvaluationResponse> displayEvaluationById( @PathVariable Long id) 
    {
        return ResponseEntity.ok(service.getEvaluationById(id));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<EvaluationResponse> updateEvaluation(@PathVariable Long id,@Valid @RequestBody EvaluationRequest request) {
        return ResponseEntity.ok(service.updateEvaluation(id, request));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteEvaluation(@PathVariable Long id) {
        service.deleteEvaluation(id);
        return ResponseEntity.ok("Evaluation deleted successfully");
    }
}