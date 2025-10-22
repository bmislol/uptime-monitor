package com.bmislol.uptime_monitor.log;

import org.springframework.data.jpa.repository.JpaRepository;

// this repo will manage the StatusLog entity inside of the db
public interface StatusLogRepository extends JpaRepository<StatusLog, Long>{
    
}
