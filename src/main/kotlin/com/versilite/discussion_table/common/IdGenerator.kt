package com.versilite.discussion_table.common

import org.springframework.stereotype.Service
import java.util.*

@Service
class IdGenerator {
    fun generateId(): UUID = UUID.randomUUID()
}
