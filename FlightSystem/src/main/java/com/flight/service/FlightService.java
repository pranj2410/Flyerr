package com.flight.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.flight.error.NullException;
import com.flight.error.ResourceNotFound;
import com.flight.model.Flight;
import com.flight.repo.FlightDAO;
@Service
public class FlightService implements IFlightService{
	ArrayList<Flight> flights = new ArrayList<Flight>();
	@Autowired

	FlightDAO flightDAO;
	
	@Override
	public List<Flight> findAllflights() {
		// TODO Auto-generated method stub
		return flightDAO.getAllFlights();
	}

	@Override
	public Flight getflight(int flightNo) throws ResourceNotFound {
		return flightDAO.findbyId(flightNo)
				.orElseThrow(() -> new ResourceNotFound("flight is not available:" + flightNo));
	}

	@Override
	public Optional<Flight> deleteFlight(int flightNo) throws ResourceNotFound {
		Flight deletedFlight = flightDAO.findbyId(flightNo)
				.orElseThrow(() -> new ResourceNotFound("flight is not available:" + flightNo));
		flightDAO.deleteByflightId(flightNo);
		return Optional.of(deletedFlight);
	}

	@Override
	public int createFlight(Flight newFlight) {
		// TODO Auto-generated method stub
		return flightDAO.saveFlight(newFlight);
	}

	@Override
	public Flight getFlightById(int id) throws ResourceNotFound, NullException {
		Flight updatedflight = flightDAO.findbyId(id).orElseThrow(()-> new ResourceNotFound ("flight is not available:"+id));
		return updatedflight;
	}
	public Flight update(Flight f,int id) throws ResourceNotFound {
		flightDAO.findbyId(id)
				.orElseThrow(() -> new ResourceNotFound("flight is not available:" + id));
		flightDAO.updateFlight(f, id);
		f.setId(id);
		return f;
	}
			
	

	


}
