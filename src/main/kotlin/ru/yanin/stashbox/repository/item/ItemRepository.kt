package ru.yanin.stashbox.repository.item

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import ru.yanin.stashbox.domain.item.Item
import java.util.UUID

@Repository
interface ItemRepository : JpaRepository<Item, UUID>
