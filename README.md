# フェスナビ (FesNavi) - お祭り特化型ロケーションマップ

フェスナビは、祭り会場での移動体験を支援するモバイル最適化 Web アプリケーションです。HTML5 Geolocation を活用して現在地を取得し、Google Maps 上に屋台、トイレ、イベント、ゲームなどのスポットを表示します。

本 MVP では、2026 年 6 月 5 日開催の熱田まつり現地テストを想定し、熱田神宮から白鳥公園周辺までの導線に沿ったスポットデータを実装しています。ユーザーは各スポットを地図上で確認し、20m 以内まで近づくとチェックイン、いわゆる「スタンプ」を獲得できます。

## Tech Stack

### Backend

- Java
- Spring Boot
- Thymeleaf
- JSON API

### Frontend

- Vanilla JavaScript
- HTML5
- CSS3

### API & Infra

- Google Maps JavaScript API
- Cloudflare Quick Tunnel (`cloudflared`)

## Key Features

- Google Maps を利用した動的マーカー表示
- `/api/spots` から取得するスポットデータ表示
- カテゴリフィルタリング
  - フード
  - ゲーム
  - イベント
  - 施設
- Haversine 公式による現在地とスポット間のリアルタイム距離計算
- 20m 圏内で有効化されるチェックイン機能
- LocalStorage によるチェックイン履歴の永続保存
- ページ再読み込み後も訪問済みスポットを復元
- 訪問済みマーカーのグレースケール表示とアニメーション停止
- OS 環境変数を利用した Google Maps API キーの安全な注入

## Project Structure

- `FestivalController`: Thymeleaf のトップページを返し、Google Maps API キーを注入します。
- `FestivalSpotApiController`: スポット一覧を JSON として返します。
- `FestivalSpotService`: スポットデータ、距離計算、チェックイン判定を管理します。
- `src/main/resources/static/css/app.css`: 画面スタイルを管理します。
- `src/main/resources/static/js/app.js`: Google Maps、位置情報、チェックイン操作を管理します。

## How to Run

Google Maps JavaScript API を利用するため、起動前に `GOOGLE_MAPS_API_KEY` を OS 環境変数として設定してください。

```zsh
export GOOGLE_MAPS_API_KEY="your-google-maps-api-key"
./gradlew bootRun
```

アプリケーションはデフォルトで以下の URL から確認できます。

```text
http://localhost:8082/
```

スポットデータ API は以下から確認できます。

```text
http://localhost:8082/api/spots
```

## Testing

```zsh
GOOGLE_MAPS_API_KEY=test-key ./gradlew test
```

テストでは Spring Boot の起動確認に加えて、距離計算、チェックイン判定、トップページのレンダリング、スポット JSON API を検証しています。

## Mobile Testing with Cloudflare Quick Tunnel

スマートフォンなど外部端末からローカル環境へアクセスする場合は、Cloudflare Quick Tunnel を利用できます。

Spring Boot を起動した状態で、別ターミナルから以下を実行してください。

```zsh
cloudflared tunnel --url http://localhost:8082
```

コマンド実行後に表示される `https://*.trycloudflare.com` 形式の URL をスマートフォンで開くことで、現地に近いモバイル環境で動作確認できます。

## Environment Variables

`src/main/resources/application.properties` では、Google Maps API キーを以下のように環境変数から読み込みます。

```properties
google.maps.api.key=${GOOGLE_MAPS_API_KEY}
```

API キーはリポジトリへ直接コミットせず、OS 環境変数、IDE の実行構成、またはデプロイ環境のシークレット管理機能で設定してください。

## Notes

- Google Maps API キーには、Google Cloud Console 側で HTTP リファラ制限および利用 API 制限を設定することを推奨します。
- 本プロジェクトは MVP 1.0 として、熱田まつり現地テストに必要な主要機能を優先して実装しています。
