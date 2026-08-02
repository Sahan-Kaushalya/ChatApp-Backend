package socket;

import com.google.gson.JsonObject;
import dto.UserDTO;
import entity.Chat;
import entity.FriendList;
import entity.Status;
import entity.Users;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.hibernate.Criteria;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.criterion.Criterion;
import org.hibernate.criterion.LogicalExpression;
import org.hibernate.criterion.Restrictions;
import util.HibernateUtil;

public class UserService {

    public static void updateLogInStatus(int userId) {
        updateStatus(userId, Status.ONLINE);
    }

    public static void updateLogOutStatus(int userId) {
        updateStatus(userId, Status.OFFLINE);
    }

    private static void updateStatus(int userId, Status status) {
        Session s = HibernateUtil.getSessionFactory().openSession();
        Users fromUser = (Users) s.get(Users.class, userId);
        fromUser.setStatus(status);
        fromUser.setUpdatedAt(new Date());
        s.update(fromUser);
        s.beginTransaction().commit();
    }

    public static void updateFriendChatStatus(int userId) {
        Session s = HibernateUtil.getSessionFactory().openSession();
        Criteria c1 = s.createCriteria(FriendList.class);
        c1.add(Restrictions.eq("user_id.id", userId));
        c1.add(Restrictions.eq("status", Status.ACTIVE));
        // get active friend List
        List<FriendList> myFriends = c1.list();

        Transaction tr = s.beginTransaction();
        for (FriendList myFriend : myFriends) {
            Users me = myFriend.getUser_id();
            Users friend = myFriend.getFriend_id();

            if (me.getStatus().equals(Status.ONLINE)) {
                Criteria c2 = s.createCriteria(Chat.class);
                Criterion rest1 = Restrictions.and(Restrictions.eq("from", friend),
                        Restrictions.eq("to", me), Restrictions.eq("status", Status.SEND));
                c2.add(rest1);
                List<Chat> chats = c2.list();
                for (Chat chat : chats) {
                    chat.setStatus(Status.DELIVERED);
                    chat.setUpdatedAt(new Date());
                    s.update(chat);
                }
            }
        }
        tr.commit();
        s.close();
    }

    public static Map<String, Object> getFriendData(int friendId) { // single chat header data
        Session s = HibernateUtil.getSessionFactory().openSession();
        Users friend = (Users) s.get(Users.class, friendId);
        s.close();
        Map<String, Object> envelope = new HashMap<>();
        envelope.put("type", "friend_data");
        envelope.put("payload", friend);
        return envelope;
    }

    public static Map<String, Object> getAllUsers(int userId) {
        try {
            Session s = HibernateUtil.getSessionFactory().openSession();
            Map<String, Object> map = new HashMap();
            List<UserDTO> userDTOs = new ArrayList<>();
            
            Criteria c1 = s.createCriteria(FriendList.class);
            c1.add(Restrictions.eq("user_id.id", userId));
            c1.add(Restrictions.eq("status", Status.ACTIVE));
            List<FriendList> myFriends = c1.list();

            
            for (FriendList myFriend : myFriends) { // OFFLINE/ ONLINE
                Users user = myFriend.getFriend_id(); // user object
                UserDTO dto = new UserDTO();
                dto.setId(user.getId());
                dto.setFirstName(user.getFirstName());
                dto.setLastName(user.getLastName());
                dto.setDisplayName(myFriend.getDisplayName());
                dto.setCountryCode(user.getCountryCode());
                dto.setContactNo(user.getContactNo());
                dto.setProfileImage(ProfileService.getProfileUrl(user.getId()));
                dto.setCreatedAt(user.getCreatedAt());
                dto.setUpdatedAt(user.getUpdatedAt());
                dto.setStatus(user.getStatus());
                userDTOs.add(dto);
            }

            map.put("type", "all_users");
            map.put("payload", userDTOs);
            return map;
        } catch (HibernateException e) {
            throw new RuntimeException(e);
        }
    }

    public static Map<String, Object> saveNewContact(int myId, Users user) {
        Session s = HibernateUtil.getSessionFactory().openSession();

        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("responseStatus", Boolean.FALSE);
        Criteria c1 = s.createCriteria(Users.class);
        c1.add(Restrictions.and(Restrictions.eq("countryCode", user.getCountryCode()),
                Restrictions.eq("contactNo", user.getContactNo())));
        Users u1 = (Users) c1.uniqueResult();
        if (u1 == null) {
            responseObject.addProperty("message", "This user not in ChatApp");
        } else {
            Users me = (Users) s.get(Users.class, myId);
            // check this user already added to the FriendList Table
            Criteria c2 = s.createCriteria(FriendList.class);
            c2.add(Restrictions.and(Restrictions.eq("user_id", me),
                    Restrictions.eq("friend_id", u1)));
            FriendList friendList = (FriendList) c2.uniqueResult();
            responseObject.addProperty("responseStatus", Boolean.TRUE);

            if (friendList == null) {
                FriendList fl = new FriendList(me, u1, user.getFirstName() + " " + user.getLastName());
                s.save(fl);
                responseObject.addProperty("message", "This user added to friend list");
            } else {
                friendList.setDisplayName(user.getFirstName() + " " + user.getLastName());
                s.update(friendList);
                responseObject.addProperty("message", "This user alreedy in friend list");
            }
        }
        s.beginTransaction().commit();
        s.close();
        Map<String, Object> map = new HashMap<>();
        map.put("type", "new_contact_response_text");
        map.put("payload", responseObject);
        return map;
    }
    
        public static Map<String, Object> getMyProfileData(int userId) {
        Session s = HibernateUtil.getSessionFactory().openSession();
        Users user = (Users) s.get(Users.class, userId);
        UserDTO dto = new UserDTO();
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setCountryCode(user.getCountryCode());
        dto.setContactNo(user.getContactNo());
        dto.setProfileImage(ProfileService.getProfileUrl(userId));

        s.close();
        Map<String, Object> map = new HashMap();
        map.put("type", "user_profile");
        map.put("payload", dto);
        return map;
    }
}
