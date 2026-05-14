package com.srms.backend.repository;
import com.srms.backend.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
@Repository public interface NotificationRepository extends JpaRepository<NotificationEntity, Long> {}

