package app.dam.push;

/** 알림 문구. 서버가 보내므로 문구를 고쳐도 앱 심사 없이 바뀐다. */
final class PushMessages {

    static final String TITLE = "담.";

    enum Kind {
        /** 둘 다 아직 안 담았다. */
        DAILY,
        /** 상대는 이미 담았다. */
        DAILY_PARTNER_KEPT,
        /** 상대가 방금 담았다. */
        PARTNER
    }

    private PushMessages() {
    }

    /** partnerName 이 null 이면 방이 없거나 상대가 이름을 아직 안 정했다. */
    static String body(Kind kind, String lang, String partnerName) {
        boolean named = partnerName != null && !partnerName.isBlank();
        return switch (lang) {
            case "ja" -> japanese(kind, named ? partnerName + "さん" : null);
            case "en" -> english(kind, named ? partnerName : null);
            default -> korean(kind, named ? partnerName : null);
        };
    }

    private static String korean(Kind kind, String name) {
        return switch (kind) {
            case DAILY -> name == null
                    ? "오늘 하루는 무슨 색이었나요? 🎨 한 장으로 담아 봐요!"
                    : "오늘 하루는 무슨 색이었나요? 🎨 " + name + with(name, "과", "와") + " 한 장씩 담아 봐요!";
            case DAILY_PARTNER_KEPT -> (name == null ? "상대" : name) + with(name, "은", "는")
                    + " 벌써 오늘을 담았어요 👀 이제 내 차례!";
            case PARTNER -> (name == null ? "상대" : name) + with(name, "이", "가") + " 방금 오늘을 담았어요 💌 어떤 색인지 보러 갈까요?";
        };
    }

    private static String english(Kind kind, String name) {
        return switch (kind) {
            case DAILY -> name == null
                    ? "What color was your day? 🎨 Keep it in one photo!"
                    : "What color was your day? 🎨 Keep one each with " + name + "!";
            case DAILY_PARTNER_KEPT -> (name == null ? "Your partner" : name) + " already kept today 👀 Your turn!";
            case PARTNER -> (name == null ? "Your partner" : name) + " just kept today 💌 Come see the color!";
        };
    }

    private static String japanese(Kind kind, String name) {
        return switch (kind) {
            case DAILY -> name == null
                    ? "今日はどんな色の一日でしたか？🎨 一枚で残そう！"
                    : "今日はどんな色の一日でしたか？🎨 " + name + "と一枚ずつ残そう！";
            case DAILY_PARTNER_KEPT -> (name == null ? "相手" : name) + "はもう今日を残しました👀 次はあなたの番！";
            case PARTNER -> (name == null ? "相手" : name) + "が今日を残しました💌 どんな色か見に行こう！";
        };
    }

    /**
     * 받침이 있으면 앞의 조사, 없으면 뒤의 조사. 한글이 아니면(영문 이름 등) 받침이
     * 없는 것으로 본다. name 이 null 이면 "상대"에 맞춘다.
     */
    static String with(String name, String afterConsonant, String afterVowel) {
        String word = name == null ? "상대" : name;
        char last = word.charAt(word.length() - 1);
        boolean hangul = last >= 0xAC00 && last <= 0xD7A3;
        boolean consonant = hangul && (last - 0xAC00) % 28 != 0;
        return consonant ? afterConsonant : afterVowel;
    }
}
