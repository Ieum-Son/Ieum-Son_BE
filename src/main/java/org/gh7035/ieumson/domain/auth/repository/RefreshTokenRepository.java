package org.gh7035.ieumson.domain.auth.repository;

import org.gh7035.ieumson.domain.auth.model.RefreshToken;
import org.springframework.data.repository.CrudRepository;

public interface RefreshTokenRepository extends CrudRepository<RefreshToken, String>, RefreshTokenRepositoryCustom {
}
