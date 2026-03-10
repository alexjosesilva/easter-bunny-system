package com.easterbunny.validation.controller;

import com.easterbunny.validation.service.ValidationService;
import com.easterbunny.shared.dto.ApiResponse;
import com.easterbunny.shared.dto.OrderDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController