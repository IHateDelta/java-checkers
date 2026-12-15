package lab.daniel_and_filip.java_checkers.communication;

import java.io.Serializable;

/**
 *
 * @author daniel
 */
public class MessageData<DataType extends Serializable> implements Serializable{
    private final DataType data;
    public MessageData(DataType _data){
        data = _data;
    }
    public final DataType getRawData(){
        return data;
    }
}
