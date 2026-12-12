package ru.yanin.stashbox.domain

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.OneToOne
import jakarta.persistence.Table
import org.hibernate.proxy.HibernateProxy
import java.time.Instant

@Entity
@Table(name = "current_section")
class CurrentSection(
    @Id
    @Column(name = "user_id", updatable = false)
    var userId: Long,
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, insertable = false, updatable = false)
    var user: User,
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "section_id", unique = true)
    var section: Section? = null,
    @Column(name = "updated_at")
    var updatedAt: Instant? = null,
    @Column(name = "created_at", updatable = false)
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
        other as CurrentSection

        return userId == other.userId
    }

    final override fun hashCode(): Int =
        if (this is HibernateProxy) this.hibernateLazyInitializer.persistentClass.hashCode() else javaClass.hashCode()
}
