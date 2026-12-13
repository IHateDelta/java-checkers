package lab.daniel_and_filip.java_checkers.communication;

/**
 *
 * @author daniel
 */
public enum MessageType {
    V_CONNECT(MessageSender.SERVER, MessageRequest.VALIDATE),
    SET_NAME(MessageSender.CLIENT, MessageRequest.SEND_CONTENT),
    V_SET_NAME(MessageSender.SERVER, MessageRequest.VALIDATE),
    I_UPDATE_LOBBY(MessageSender.SERVER, MessageRequest.INFORM), 
    CREATE_GAME(MessageSender.CLIENT, MessageRequest.SEND_BLANK),
    V_CREATE_GAME(MessageSender.SERVER, MessageRequest.VALIDATE),
    LEAVE_GAME(MessageSender.CLIENT, MessageRequest.SEND_BLANK),
    V_LEAVE_GAME(MessageSender.SERVER, MessageRequest.VALIDATE),
    JOIN_GAME(MessageSender.CLIENT, MessageRequest.SEND_CONTENT),
    V_JOIN_GAME(MessageSender.SERVER, MessageRequest.VALIDATE),
    I_PLAYER_JOINED(MessageSender.SERVER, MessageRequest.INFORM),
    I_PLAYER_LEFT(MessageSender.SERVER, MessageRequest.INFORM),
    START_GAME(MessageSender.CLIENT, MessageRequest.SEND_BLANK),
    V_START_GAME(MessageSender.SERVER, MessageRequest.VALIDATE),
    I_GAME_STARTED(MessageSender.SERVER, MessageRequest.INFORM),
    I_UPDATE_GAME(MessageSender.SERVER, MessageRequest.INFORM),
    SEND_MOVE(MessageSender.CLIENT, MessageRequest.SEND_CONTENT),
    V_SEND_MOVE(MessageSender.SERVER, MessageRequest.VALIDATE),
    I_GAME_FINISHED(MessageSender.SERVER, MessageRequest.INFORM);
    
    private final MessageSender messageSender;
    private final MessageRequest messageRequest;
    
    private MessageType(MessageSender _messageSender, MessageRequest _messageRequest){
        messageSender = _messageSender;
        messageRequest = _messageRequest;
    }
    
    public MessageSender getSender(){
        return messageSender;
    }
    
    public MessageRequest getRequest(){
        return messageRequest;
    }
}