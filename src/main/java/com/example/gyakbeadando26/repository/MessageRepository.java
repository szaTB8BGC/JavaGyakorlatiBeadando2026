
package com.example.gyakbeadando26.repository;

import com.example.gyakbeadando26.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository
        extends JpaRepository<Message, Long> {

    List<Message> findAllByOrderByCreatedAtDescIdDesc();

    List<Message> findTop5ByOrderByCreatedAtDescIdDesc();

}
