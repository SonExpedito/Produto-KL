package com.goti.produto.repository;
import com.goti.produto.model.LiveStream;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.Optional;
public interface LiveStreamRepository extends JpaRepository<LiveStream,String> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from LiveStream l where l.id = :id")
    Optional<LiveStream> bloquear(@Param("id") String id);
}
