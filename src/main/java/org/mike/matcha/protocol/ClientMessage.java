package org.mike.matcha.protocol;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "type",
    visible = true
)
@JsonSubTypes({
    @JsonSubTypes.Type(value = CreateMatchRequest.class, name = "create_match"),
    @JsonSubTypes.Type(value = GetMatchesRequest.class, name = "get_matches"),
    @JsonSubTypes.Type(value = JoinMatchRequest.class, name = "join_match"),
    @JsonSubTypes.Type(value = LeaveMatchRequest.class, name = "leave_match"),
    @JsonSubTypes.Type(value = MoveMessage.class, name = "input"),
})
public sealed interface ClientMessage permits CreateMatchRequest, GetMatchesRequest, JoinMatchRequest, MoveMessage, LeaveMatchRequest {
    
}
