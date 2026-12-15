package com.kwanzagest.transacao.repository;

import com.kwanzagest.transacao.entity.TransactionAttachment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TransactionAttachmentRepository extends JpaRepository<TransactionAttachment, UUID> {

    List<TransactionAttachment> findAllByTransactionId(UUID transactionId);
}