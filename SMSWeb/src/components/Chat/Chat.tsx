// src/components/Chat.tsx
import React, { useState, useEffect } from 'react';
//import { ChatFeed, Message } from 'react-chat-ui';
import { Box, TextField, IconButton } from '@mui/material';
import SendIcon from '@mui/icons-material/Send';
import { useAuth } from '../../context/AuthContext';
import { IChatMessageGroup, ISendMessage } from '../../api/Payload';
import { ChatActions } from '../../api/actions/ChatActions';

const Chat: React.FC = () => {
  /*const [messages, setMessages] = useState<Message[]>([]);
  const [groups, setGroups] = useState<IChatMessageGroup[]>([]);
  const [messageText, setMessageText] = useState('');
  const auth = useAuth();

  useEffect(() => {
    ChatActions.GetGroups({}).then((res) => {
      if (res.payload) {
        setGroups(res.payload);
        ChatActions.FetchMessagesInGroup({ groupId: res.payload[0].id }, 100, 0).then((r) => {
          if (r.payload) {
            setMessages(r.payload.filter(msg => msg.content)
            .map(msg => new Message({
              id: auth.authUser?.username === msg.user.username ? 0 : 1,
              message: msg.content || "",
              senderName: msg.user.username
            })))
            setMessageText('');
          }
        });
      }
    });
  }, [auth]);

  const handleSendMessage = () => {
    if (messageText.trim() === '') return;
    if (groups && groups.length > 0 && messageText) {
      const newMessage: ISendMessage = {
        senderId: auth.authUser?.userRole.id,
        groupId: groups[0].id,
        content: messageText,
        contentType: 'text',
      };
      ChatActions.SendMessage(newMessage).then(() => {
        ChatActions.FetchMessagesInGroup({ groupId: groups[0].id }, 100, 0).then((res) => {
          if (res.payload) {
            setMessages([
              ...messages,
              new Message({
                id: 0,
                message: messageText,
              }),
            ]);
            setMessageText('');
          }
        });
      });
    }
  };

  return (<>
    <Box sx={{ height: '400px', overflow: 'auto' }}>
      <ChatFeed
        messages={messages} // Array of message objects
        isTyping={false}
        hasInputField={false}
        showSenderName
      />
    </Box>

    <Box sx={{ display: 'flex', padding: 1, borderTop: '1px solid #ddd' }}>
        <TextField
          fullWidth
          value={messageText}
          onChange={(e) => setMessageText(e.target.value)}
          placeholder="Type a message..."
          onKeyPress={(e) => e.key === 'Enter' && handleSendMessage()}
        />
        <IconButton onClick={handleSendMessage} sx={{ marginLeft: 1 }}>
          <SendIcon />
        </IconButton>
      </Box>
    </>
  );*/
  return <></>
};

export default Chat;
