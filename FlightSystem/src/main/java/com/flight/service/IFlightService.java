package com.flight.service;
import java.util.*;

import com.flight.error.NullException;
import com.flight.error.ResourceNotFound;
import com.flight.model.*;
public interface IFlightService {
	
	List<Flight> findAllflights();
	Flight getflight(int flightNo) throws ResourceNotFound;
	Optional<Flight> deleteFlight(int flightNo) throws ResourceNotFound;
	int createFlight(Flight newFlight);
	Flight getFlightById(int id) throws ResourceNotFound, NullException;
	Flight update(Flight nf, int id) throws ResourceNotFound;
}
