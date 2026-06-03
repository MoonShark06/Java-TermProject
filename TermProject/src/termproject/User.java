package termproject;

public class User {
    public String id;
    public String password;
    public String nickname;
    
    public int coin;
    public boolean[] ownedProfiles;
    public int equippedProfile;
    public int cafeBest;
    public int colorFindBest;
    public int numberClickBest;
    public int tagBest;

    public User(String id, String password, String nickname) {
        this.id = id;
        this.password = password;
        this.nickname = nickname;

        coin = 0;
        ownedProfiles = new boolean[8];
        ownedProfiles[0] = true;
        equippedProfile = 0;
        cafeBest = 0;
        colorFindBest = 0;
        numberClickBest = 0;
        tagBest = 0;
    }
}
