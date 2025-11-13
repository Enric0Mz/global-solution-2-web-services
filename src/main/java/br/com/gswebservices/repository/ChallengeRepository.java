package br.com.gswebservices.repository;

import br.com.gswebservices.entity.Challenge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChallengeRepository extends JpaRepository<Challenge, Long> {

    List<Challenge> findByRecrutadorId(Long recrutadorId);
}