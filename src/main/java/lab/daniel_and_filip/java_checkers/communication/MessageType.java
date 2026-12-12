/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package lab.daniel_and_filip.java_checkers.communication;

/**
 *
 * @author daniel
 */
public enum MessageType {
    R_CONNECT(MessageSender.SERVER),
    SET_NAME(MessageSender.CLIENT),
    R_SET_NAME(MessageSender.SERVER),
    CREATE_GAME(MessageSender.CLIENT),
    R_CREATE_GAME(MessageSender.SERVER),
    LEAVE_GAME(MessageSender.CLIENT),
    R_LEAVE_GAME(MessageSender.SERVER),
    JOIN_GAME(MessageSender.CLIENT),
    R_JOIN_GAME(MessageSender.SERVER),
    I_PLAYER_JOINED(MessageSender.SERVER),
    I_PLAYER_LEFT(MessageSender.SERVER),
    START_GAME(MessageSender.CLIENT),
    R_START_GAME(MessageSender.SERVER),
    I_GAME_STARTED(MessageSender.SERVER),
    I_UPDATE_GAME(MessageSender.SERVER),
    SEND_MOVE(MessageSender.CLIENT),
    R_SEND_MOVE(MessageSender.SERVER),
    I_GAME_FINISHED(MessageSender.SERVER);
    
    private MessageSender messageSender;
    
    private MessageType(MessageSender _messageSender){
        messageSender=_messageSender;
    }
    
    public MessageSender getSender(){
        return messageSender;
    }
}