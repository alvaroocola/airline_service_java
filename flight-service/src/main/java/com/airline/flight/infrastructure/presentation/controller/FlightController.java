package com.airline.flight.infrastructure.presentation.controller;

import com.airline.common.web.ApiResponse;
import com.airline.flight.application.dto.AirportDto;
import com.airline.flight.application.dto.FlightDto;
import com.airline.flight.application.usecases.CreateFlight;
import com.airline.flight.application.usecases.GenerateFlights;
import com.airline.flight.application.usecases.GetAirports;
import com.airline.flight.application.usecases.GetFlight;
import com.airline.flight.application.usecases.SearchFlights;
import com.airline.flight.infrastructure.presentation.request.CreateFlightRequest;
import com.airline.flight.infrastructure.presentation.request.GenerateFlightsRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** El controlador solo atiende HTTP: traduce la petición y llama a un caso de uso. */
@RestController
@RequestMapping("/flights")
public class FlightController {

    private static final String IATA = "^[A-Z]{3}$";

    private final CreateFlight createFlight;
    private final GenerateFlights generateFlights;
    private final SearchFlights searchFlights;
    private final GetFlight getFlight;
    private final GetAirports getAirports;

    public FlightController(CreateFlight createFlight, GenerateFlights generateFlights, SearchFlights searchFlights,
                            GetFlight getFlight, GetAirports getAirports) {
        this.createFlight = createFlight;
        this.generateFlights = generateFlights;
        this.searchFlights = searchFlights;
        this.getFlight = getFlight;
        this.getAirports = getAirports;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FlightDto create(@Valid @RequestBody CreateFlightRequest request) {
        return createFlight.execute(request.toCommand());
    }

    @PostMapping("/generate")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Map<String, Long>> generate(@Valid @RequestBody GenerateFlightsRequest request) {
        GenerateFlights.Result result =
                generateFlights.execute(request.minFlights(), request.maxFlights(), request.months());
        return ApiResponse.success(Map.of("numberOfFlights", result.numberOfFlights()),
                result.alreadyGenerated() ? "Task has already completed" : "Task completed", HttpStatus.OK.value());
    }

    @GetMapping("/departure")
    public List<AirportDto> airports() {
        return getAirports.execute();
    }

    /** @RequestParam: valores de la consulta (?departureAirport=LIM). */
    @GetMapping("/available")
    public List<FlightDto> available(
            @RequestParam @Pattern(regexp = IATA, message = "departureAirport must be an IATA code (3 uppercase letters)")
            String departureAirport,
            @RequestParam @Pattern(regexp = IATA, message = "arrivalAirport must be an IATA code (3 uppercase letters)")
            String arrivalAirport,
            @RequestParam Instant startDate,
            @RequestParam Instant endDate) {
        return searchFlights.execute(departureAirport, arrivalAirport, startDate, endDate);
    }

    /** @PathVariable: valores de la ruta (/flights/get/{id}). */
    @GetMapping("/get/{id}")
    public FlightDto byId(@PathVariable @Pattern(regexp = "^[a-fA-F0-9]{24}$", message = "id must be a valid id")
                          String id) {
        return getFlight.execute(id);
    }
}
