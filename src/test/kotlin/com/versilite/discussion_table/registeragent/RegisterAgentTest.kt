package com.versilite.discussion_table.registeragent

import com.versilite.discussion_table.common.Event
import com.versilite.discussion_table.common.support.RandomData
import com.versilite.discussion_table.domain.AgentAggregate
import com.versilite.discussion_table.common.CommandException
import org.axonframework.test.aggregate.AggregateTestFixture
import org.axonframework.test.aggregate.FixtureConfiguration
import org.junit.jupiter.api.BeforeEach
import org.hamcrest.Matcher
import org.hamcrest.Matchers
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions
import com.versilite.discussion_table.domain.commands.registeragent.RegisterAgentCommand
import com.versilite.discussion_table.events.AgentRegisteredEvent
import java.util.UUID

/**
            comment
*/
class RegisterAgentTest {

    private lateinit var fixture: FixtureConfiguration<AgentAggregate>

    @BeforeEach
    fun setUp() {
        fixture = AggregateTestFixture(AgentAggregate::class.java)
    }

    @Test
    fun `Register Agent Test`() {
      //GIVEN
      val events = mutableListOf<Event>()
      
     
    

      //WHEN
      val command = RegisterAgentCommand(
 					aggregateId = UUID.fromString("4607a509-ef5a-4f9d-bb2a-cae04603e3d1"),
	agent_name = RandomData.newInstance {  },
	system_prompt = RandomData.newInstance {  },
	normal_prompt = RandomData.newInstance {  }
            )

      //THEN
      val expectedEvents = mutableListOf<Event>()
      
               expectedEvents.add(RandomData.newInstance<AgentRegisteredEvent> { 
               	this.aggregateId = command.aggregateId
	this.agent_name = command.agent_name
	this.system_prompt = command.system_prompt
	this.normal_prompt = command.normal_prompt
                })   
                

      fixture.given(events)
        .`when`(command)
        .expectSuccessfulHandlerExecution()
                .expectEvents(*expectedEvents.toTypedArray())
    }

}
