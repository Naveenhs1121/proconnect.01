package com.proconnect.proconnect;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

@Service
public class ChatService {

    @Autowired
    private ChatRepository chatRepository;

    @Autowired
    private UserRepository userRepo;
    
    @Autowired
    private ProfessionalRepository proRepo;

    public ChatMessage save(ChatMessage chatMessage) {
        return chatRepository.save(chatMessage);
    }

    public List<ChatMessage> findChatMessages(Long senderId, Long recipientId) {
        List<ChatMessage> sentBySender = chatRepository.findBySenderIdAndRecipientId(senderId, recipientId);
        List<ChatMessage> sentByRecipient = chatRepository.findBySenderIdAndRecipientId(recipientId, senderId);
        
        Set<ChatMessage> distinctMessages = new HashSet<>();
        distinctMessages.addAll(sentBySender);
        distinctMessages.addAll(sentByRecipient);

        List<ChatMessage> allMessages = new ArrayList<>(distinctMessages);
        
        allMessages.sort(Comparator.comparing(ChatMessage::getTimestamp));
        return allMessages;
    }

    public List<ConversationDTO> getConversations(Long userId) {
        List<Long> senders = chatRepository.findDistinctSenders(userId);
        List<Long> recipients = chatRepository.findDistinctRecipients(userId);

        Set<Long> allPartnerIds = new HashSet<>();
        allPartnerIds.addAll(senders);
        allPartnerIds.addAll(recipients);

        List<ConversationDTO> conversations = new ArrayList<>();

        for (Long partnerId : allPartnerIds) {
            // Try to find as Pro
            Professional pro = proRepo.findById(partnerId).orElse(null);
            if (pro != null) {
                conversations.add(new ConversationDTO(pro.getId(), pro.getName(), "PROFESSIONAL"));
            } else {
                // Try to find as User
                User user = userRepo.findById(partnerId).orElse(null);
                if (user != null) {
                    conversations.add(new ConversationDTO(user.getId(), user.getName(), "USER"));
                }
            }
        }
        return conversations;
    }
}
