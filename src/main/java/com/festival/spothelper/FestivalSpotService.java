package com.festival.spothelper;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class FestivalSpotService {

    public static final GeoPoint FESTIVAL_CENTER = new GeoPoint(35.1280, 136.9050);
    public static final int CHECK_IN_LIMIT_METERS = 20;

    private final List<FestivalSpot> spots = List.of(
            new FestivalSpot(1, "event", "🎇 花火鑑賞メインエリア (白鳥公園)", "白鳥公園から花火をゆったり眺められるメイン鑑賞エリアです。", 35.1305, 136.8995, "🎇"),
            new FestivalSpot(2, "event", "🏮 献灯まきわら (熱田神宮 東門)", "熱田まつりらしい献灯まきわらを東門付近で楽しめます。", 35.1278, 136.9105, "🏮"),
            new FestivalSpot(3, "event", "🏮 献灯まきわら (熱田神宮 南門)", "南門側の参拝導線に近い献灯まきわらスポットです。", 35.1250, 136.9085, "🏮"),
            new FestivalSpot(4, "food", "🐙 名物たこ焼き屋台 (神宮前駅側)", "駅から会場へ向かう途中で立ち寄りやすいたこ焼き屋台です。", 35.1265, 136.9118, "🐙"),
            new FestivalSpot(5, "food", "🍎 りんご飴・チョコバナナ (東門参道)", "甘い屋台メニューを探すときに便利な東門参道のスポットです。", 35.1275, 136.9095, "🍎"),
            new FestivalSpot(6, "food", "🍜 大盛り焼きそば (白鳥公園 連絡橋付近)", "白鳥公園方面へ移動する途中に寄りやすい焼きそば屋台です。", 35.1290, 136.9030, "🍜"),
            new FestivalSpot(7, "food", "🍗 台湾からあげ (南門広場)", "南門広場近くで食べ歩きしやすいからあげ屋台です。", 35.1255, 136.9080, "🍗"),
            new FestivalSpot(8, "food", "🍧 かき氷・ラムネ (白鳥庭園前)", "暑い日の休憩に使いやすい冷たいメニューの屋台です。", 35.1320, 136.9000, "🍧"),
            new FestivalSpot(9, "food", "🍢 焼き鳥・串焼き (神宮前 商店街)", "神宮前の商店街側で串焼きを楽しめるスポットです。", 35.1258, 136.9115, "🍢"),
            new FestivalSpot(10, "game", "🐟 金魚すくい (神宮前駅前)", "駅前で気軽に遊べる金魚すくいスポットです。", 35.1260, 136.9120, "🐟"),
            new FestivalSpot(11, "game", "🔫 射的・くじ引き (東門参道)", "射的やくじ引きを楽しめる東門参道の定番スポットです。", 35.1280, 136.9090, "🔫"),
            new FestivalSpot(12, "game", "🎈 ヨーヨー釣り (白鳥公園側)", "白鳥公園方面で子ども連れにも立ち寄りやすい遊び場です。", 35.1310, 136.8990, "🎈"),
            new FestivalSpot(13, "facility", "🚽 トイレ (熱田神宮 南門外)", "南門外にある休憩や移動前に確認したい施設スポットです。", 35.1245, 136.9085, "🚽"),
            new FestivalSpot(14, "facility", "🚽 トイレ (白鳥公園内)", "白鳥公園内で使いやすいトイレスポットです。", 35.1300, 136.8980, "🚽"),
            new FestivalSpot(15, "facility", "🚑 救護所・迷子センター (神宮前交番付近)", "体調不良や迷子対応の目印になる施設スポットです。", 35.1268, 136.9110, "🚑")
    );

    public List<FestivalSpot> findAll() {
        return spots;
    }

    public double getDistanceMeters(GeoPoint from, GeoPoint to) {
        double earthRadiusMeters = 6_371_000;
        double fromLat = Math.toRadians(from.lat());
        double toLat = Math.toRadians(to.lat());
        double deltaLat = Math.toRadians(to.lat() - from.lat());
        double deltaLng = Math.toRadians(to.lng() - from.lng());

        double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2)
                + Math.cos(fromLat) * Math.cos(toLat)
                * Math.sin(deltaLng / 2) * Math.sin(deltaLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return earthRadiusMeters * c;
    }

    public boolean canCheckIn(GeoPoint userPosition, FestivalSpot spot) {
        return getDistanceMeters(userPosition, spot.position()) <= CHECK_IN_LIMIT_METERS;
    }
}
