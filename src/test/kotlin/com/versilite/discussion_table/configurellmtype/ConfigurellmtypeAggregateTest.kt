package com.versilite.discussion_table.configurellmtype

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
import com.versilite.discussion_table.events.AgentRegisteredEvent
import com.versilite.discussion_table.domain.commands.configurellmtype.ConfigureLlmTypeCommand
import com.versilite.discussion_table.events.LLMAgentConfiguredEvent
import java.util.UUID

/**
            comment
*/
class ConfigurellmtypeAggregateTest {

    private lateinit var fixture: FixtureConfiguration<AgentAggregate>

    @BeforeEach
    fun setUp() {
        fixture = AggregateTestFixture(AgentAggregate::class.java)
    }

    @Test
    fun `Configurellmtype Aggregate Test`() {
      //GIVEN
      val events = mutableListOf<Event>()
      
     events.add(RandomData.newInstance<AgentRegisteredEvent> {
                        	aggregateId = UUID.fromString("ddb27c18-82b4-4013-b3a9-1a1eb6f5d329")
	agent_name = RandomData.newInstance {  }
	system_prompt = RandomData.newInstance {  }
	normal_prompt = RandomData.newInstance {  }
                    })
    

      //WHEN
      val command = ConfigureLlmTypeCommand(
 					aggregateId = UUID.fromString("ddb27c18-82b4-4013-b3a9-1a1eb6f5d329"),
	LLMType = RandomData.newInstance {  }
            )

      //THEN
      val expectedEvents = mutableListOf<Event>()
      
               expectedEvents.add(RandomData.newInstance<LLMAgentConfiguredEvent> { 
               	this.aggregateId = command.aggregateId
	this.LLMType = command.LLMType
                })   
                

      fixture.given(events)
        .`when`(command)
        .expectSuccessfulHandlerExecution()
                .expectEvents(*expectedEvents.toTypedArray())
    }

}
