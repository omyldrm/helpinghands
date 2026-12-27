package be.kdg.pro3.helpinghands.repository;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("sd-jpa")
public class SdJpaEventRepository implements SpringDataEventRepository {

}
