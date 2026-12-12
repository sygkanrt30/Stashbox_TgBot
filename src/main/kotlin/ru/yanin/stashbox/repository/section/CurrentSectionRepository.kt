package ru.yanin.stashbox.repository.section

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import ru.yanin.stashbox.domain.CurrentSection

@Repository
interface CurrentSectionRepository : JpaRepository<CurrentSection, Long>
