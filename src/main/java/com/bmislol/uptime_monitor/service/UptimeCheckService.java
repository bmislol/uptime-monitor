package com.bmislol.uptime_monitor.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.bmislol.uptime_monitor.*;
import com.bmislol.uptime_monitor.endpoint.MonitoredEndpoint;
import com.bmislol.uptime_monitor.endpoint.MonitoredEndpointRepository;
import com.bmislol.uptime_monitor.log.StatusLog;
import com.bmislol.uptime_monitor.log.StatusLogRepository;

@Service
public class UptimeCheckService {
    // we need the repos to talk with  the db
    private final MonitoredEndpointRepository endpointRepository;
    private final StatusLogRepository logRepository;

    // we will use rest template to make the actual calls
    private final RestTemplate restTemplate;

    // use constructor injwection to get the tools we need
    public UptimeCheckService(MonitoredEndpointRepository endpointRepository, StatusLogRepository logRepository){
        this.endpointRepository = endpointRepository;
        this.logRepository = logRepository;
        this.restTemplate = new RestTemplate();
    }

    // this is the heart that tells the time interval
    @Scheduled(fixedRate = 60000) // every 10000 is 10s
    public void checkAllEndpoints(){
        System.out.println("--- Starting scheduled uptime check... ---");

        // get all endpoints from db
        List<MonitoredEndpoint> endpoints = endpointRepository.findAll();

        // loop through each one
        for(MonitoredEndpoint endpoint : endpoints){
            System.out.println("Checking: " + endpoint.getName() + " (" + endpoint.getUrl() + ")");

            int httpStatusCode = 0;
            int responseTimeMs = 0;
            boolean isUp = false;
            String currentStatus;

            Long startTime = System.currentTimeMillis(); // record start time

            try{
                // make the http get request
                restTemplate.getForEntity(endpoint.getUrl(),String.class);

                // if we get here the request was succesfull
                httpStatusCode = 200; // 200 indicates success
                isUp = true;
            }
            catch(Exception e){
                // if any exception happens (404, 500, timeout), we'll consider it down
                System.out.println("Checked failed for " + endpoint.getName() + ": " + e.getMessage());
                isUp = false;
                // we can try later for more specific status code
                httpStatusCode = 0;
            }

            long endTime = System.currentTimeMillis(); // record end time
            responseTimeMs = (int) (endTime - startTime);

            // create a new log object
            StatusLog newLog = new StatusLog();
            newLog.setEndpoint(endpoint);
            newLog.setCheckedAt(LocalDateTime.now());
            newLog.setUp(isUp);
            newLog.setHttpStatusCode(httpStatusCode);
            newLog.setResponseTimeMs(responseTimeMs);

            // save new log to db
            logRepository.save(newLog);

            // update the main endpoint status
            currentStatus = isUp ? "UP" : "DOWN";

            // the notification trigger
            String lastStatus = endpoint.getLastStatus();
            if (lastStatus != null && !lastStatus.equals(currentStatus)) {
                System.out.println("!!! STATUS CHANGE DETECTED for " + endpoint.getName() + 
                                   ": was " + lastStatus + ", is now " + currentStatus + " !!!");
                
                // This is where you'll trigger the alert!
                if (currentStatus.equals("DOWN")) {
                    // We'll add the Twilio/SMS logic here later
                    System.out.println("ALERT: " + endpoint.getName() + " is DOWN!");
                }
            }

            endpoint.setLastCheckedAt(newLog.getCheckedAt());
            endpoint.setLastStatus(currentStatus);
            endpointRepository.save(endpoint); // Save the updated status
        }
        System.out.println("--- Uptime check finished. ---");
    }
}
