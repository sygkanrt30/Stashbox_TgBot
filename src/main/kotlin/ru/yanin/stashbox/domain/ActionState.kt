package ru.yanin.stashbox.domain

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.proxy.HibernateProxy
import ru.yanin.stashbox.service.state.State
import java.time.Instant

@Entity
@Table(name = "action_state")
class ActionState(
    @Id
    @Column(name = "user_id", nullable = false, updatable = false)
    var userId: Long,
    @Column(name = "state", nullable = false, length = 50)
    @Enumerated(EnumType.STRING)
    var currentAction: State = State.IDLE,
    @Column(name = "updated_at")
    var updatedAt: Instant? = null,
    @Column(name = "created_at", insertable = false, updatable = false)
    var createdAt: Instant = Instant.now(),
) {
    final override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null) return false
        val oEffectiveClass =
            if (other is HibernateProxy) other.hibernateLazyInitializer.persistentClass else other.javaClass
        val thisEffectiveClass =
            if (this is HibernateProxy) this.hibernateLazyInitializer.persistentClass else this.javaClass
        if (thisEffectiveClass != oEffectiveClass) return false
        other as ActionState

        return userId == other.userId
    }

    final override fun hashCode(): Int =
        if (this is HibernateProxy) this.hibernateLazyInitializer.persistentClass.hashCode() else javaClass.hashCode()
}
