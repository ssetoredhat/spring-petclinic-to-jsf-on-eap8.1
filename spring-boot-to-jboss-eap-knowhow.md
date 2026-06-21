# Spring Boot to JBoss EAP 8.1 Migration Know-How

このドキュメントは、Spring Boot 4.1アプリケーションをJBoss EAP 8.1に移行する際に遭遇した問題と解決策をまとめたものです。

## 目次

1. [Maven設定とビルド](#maven設定とビルド)
2. [データベース初期化](#データベース初期化)
3. [JSF/Facelets特有の問題](#jsffacelets特有の問題)
4. [JSF Beanのスコープとナビゲーション](#jsf-beanのスコープとナビゲーション)
5. [PrimeFacesの使用](#primefacesの使用)
6. [JSFコンバーター](#jsfコンバーター)
7. [CSSとレイアウト](#cssとレイアウト)
8. [起動とデプロイ](#起動とデプロイ)

---

## Maven設定とビルド

### 1. JBoss EAP 8.1のチャンネルバージョンとプラグインバージョン

**問題:**
```
[ERROR] Failed to execute goal org.jboss.eap.plugins:eap-maven-plugin:1.0.1.Final-redhat-00001:package
[ERROR] Invalid Manifest caused by: Unknown schema version "1.1.0"
```

**原因:**
- eap-maven-plugin 1.0.x系はchannel manifest schema 1.1.0をサポートしていない
- channel version 1.0.1.GA-redhat-00005と互換性がない

**解決策:**
```xml
<properties>
    <version.eap.channel>1.6.1.GA-redhat-00003</version.eap.channel>
    <version.eap.maven.plugin>2.0.1.Final-redhat-00016</version.eap.maven.plugin>
</properties>
```

**利用可能なプラグインバージョンの確認方法:**
```bash
curl -s https://maven.repository.redhat.com/ga/org/jboss/eap/plugins/eap-maven-plugin/maven-metadata.xml | grep -E "<version>|<latest>"
```

### 2. eap-maven-plugin 2.0系の動作

**違い:**
- **1.0系**: bootable JAR（単一のJARファイル）を生成
- **2.0系**: `target/server/`ディレクトリにサーバー構造を生成

**pom.xml設定:**
```xml
<profile>
    <id>bootable-jar</id>
    <build>
        <plugins>
            <plugin>
                <groupId>org.jboss.eap.plugins</groupId>
                <artifactId>eap-maven-plugin</artifactId>
                <version>${version.eap.maven.plugin}</version>
                <configuration>
                    <channels>
                        <channel>
                            <manifest>
                                <groupId>org.jboss.eap.channels</groupId>
                                <artifactId>eap-8.1</artifactId>
                                <version>${version.eap.channel}</version>
                            </manifest>
                        </channel>
                    </channels>
                    <feature-packs>
                        <feature-pack>
                            <location>org.jboss.eap:wildfly-ee-galleon-pack</location>
                        </feature-pack>
                    </feature-packs>
                    <layers>
                        <layer>jsf</layer>
                        <layer>jpa</layer>
                        <layer>datasources-web-server</layer>
                        <layer>jaxrs-server</layer>
                        <layer>h2-driver</layer>
                    </layers>
                    <!-- 注: filenameオプションは削除 -->
                </configuration>
                <executions>
                    <execution>
                        <goals>
                            <goal>package</goal>
                        </goals>
                    </execution>
                </executions>
            </plugin>
        </plugins>
    </build>
</profile>
```

**起動方法:**
```bash
# ビルド
mvn clean package -Pbootable-jar -DskipTests

# 起動
cd target/server
bin/standalone.bat  # Windows
# または bin/standalone.sh  # Linux/Mac
```

### 3. Maven依存関係のキャッシュ問題

**問題:**
```
[ERROR] Failed to read artifact descriptor for com.fasterxml.jackson.core:jackson-databind:jar:2.14.2.redhat-00001
```

**原因:**
ローカルMavenリポジトリに古いメタデータがキャッシュされている

**解決策:**
```bash
# 特定のアーティファクトのキャッシュをクリア
rm -rf ~/.m2/repository/org/jboss/eap/channels/eap-8.1/

# または -U フラグで強制更新
mvn package -Pbootable-jar -DskipTests -U
```

---

## データベース初期化

### 1. EJBからCDIへの移行

**問題:**
EJB `@Singleton @Startup`を使ったDatabaseInitializerが起動時に実行されない

**原因:**
Galleon layersにEJBレイヤーが含まれていない

**Spring Boot時代のコード（動作しない）:**
```java
@Singleton
@Startup
public class DatabaseInitializer {
    @Resource(lookup = "java:jboss/datasources/PetclinicDS")
    private DataSource dataSource;
    
    @PostConstruct
    public void initialize() {
        // データベース初期化処理
    }
}
```

**修正後（CDI使用）:**
```java
@ApplicationScoped
public class DatabaseInitializer {
    @Resource(lookup = "java:jboss/datasources/PetclinicDS")
    private DataSource dataSource;
    
    // CDI Observerパターンでアプリケーション起動時に実行
    public void onStartup(@Observes @Initialized(ApplicationScoped.class) Object init) {
        initialize();
    }
    
    private void initialize() {
        // データベース初期化処理
    }
}
```

**必要なインポート:**
```java
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.Initialized;
import jakarta.enterprise.event.Observes;
```

**ログで確認:**
```
INFO  [dev.megascus.samples.jsf.petclinic.system.DatabaseInitializer] Initializing database...
INFO  [dev.megascus.samples.jsf.petclinic.system.DatabaseInitializer] Database initialized successfully
```

---

## JSF/Facelets特有の問題

### 1. action属性での三項演算子使用不可

**問題:**
```
Type: jakarta.faces.view.facelets.TagAttributeException
Message: Not a Valid Method Expression: #{ownerBean.owner.isNew() ? ownerBean.create() : ownerBean.update()}
```

**原因:**
JSFの`action`属性はメソッド式(Method Expression)を期待しており、条件式は使用できない

**NG例:**
```xml
<h:commandButton value="Save"
                 action="#{ownerBean.owner.isNew() ? ownerBean.create() : ownerBean.update()}"/>
```

**OK例:**
```xml
<!-- XHTMLファイル -->
<h:commandButton value="#{ownerBean.owner.isNew() ? 'Add Owner' : 'Update Owner'}"
                 action="#{ownerBean.save()}"/>
```

```java
// Backing Bean
public String save() {
    boolean isNew = owner.isNew();
    ownerService.save(owner);
    addMessage(FacesMessage.SEVERITY_INFO, 
               isNew ? "New Owner Created" : "Owner Values Updated");
    return "details?faces-redirect=true&ownerId=" + owner.getId();
}
```

**ポイント:**
- `value`属性（値式）では三項演算子が使用可能
- `action`属性（メソッド式）では単一のメソッド参照のみ

### 2. EL式でのJava予約語の問題

**問題:**
```
Type: jakarta.faces.view.facelets.TagAttributeException
Message: Not a Valid Method Expression: #{ownerBean.owner.new ? ...}
```

**原因:**
`new`はJavaの予約語なので、EL式で直接プロパティとして使用できない

**NG例:**
```xml
<h:outputText value="#{ownerBean.owner.new ? 'New' : 'Existing'}"/>
```

**OK例:**
```xml
<h:outputText value="#{ownerBean.owner.isNew() ? 'New' : 'Existing'}"/>
```

**エンティティクラス（BaseEntity.java）:**
```java
@MappedSuperclass
public class BaseEntity implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    public boolean isNew() {
        return this.id == null;
    }
    
    // getterは作らない: public boolean getNew() { return isNew(); }
}
```

---

## JSF Beanのスコープとナビゲーション

### 1. @RequestScoped vs @ViewScoped

**問題:**
検索結果をlist.xhtmlに表示する際、@RequestScopedのBeanでは別ページからの遷移時にデータが失われる

**原因:**
- @RequestScopedは1リクエストごとにBeanインスタンスが作成される
- ナビゲーション（find.xhtml → list.xhtml）で新しいインスタンスが作られ、検索結果が失われる
- PrimeFacesのページャーがAJAXリクエストを発行する際も、新しいインスタンスが作られる

**NG例（@RequestScoped）:**
```java
@Named("ownerBean")
@RequestScoped
public class OwnerBean {
    private List<Owner> searchResults;
    
    public String search() {
        searchResults = ownerService.findByLastNameStartingWith(searchLastName);
        return "list"; // リダイレクトなし
    }
}
```

問題点：
- find.xhtmlからlist.xhtmlへの遷移時にsearchResultsが失われる
- list.xhtmlでページャーを操作すると新しいBeanインスタンスが作られ、データがなくなる

**OK例1（検索とリスト表示を分離）:**
```java
// find.xhtml用のBean（@RequestScoped）
@Named("ownerBean")
@RequestScoped
public class OwnerBean {
    public String search() {
        // GETリダイレクトでクエリパラメータを渡す
        return "list?faces-redirect=true&lastName=" + searchLastName;
    }
}

// list.xhtml用のBean（@ViewScoped）
@Named("ownerListBean")
@ViewScoped
public class OwnerListBean implements Serializable {
    private String searchLastName;
    private List<Owner> searchResults;
    
    // f:viewParamでlastNameパラメータを受け取る
    public void loadResults() {
        searchResults = ownerService.findByLastNameStartingWith(searchLastName);
    }
}
```

```xml
<!-- list.xhtml -->
<f:metadata>
    <f:viewParam name="lastName" value="#{ownerListBean.searchLastName}"/>
    <f:viewAction action="#{ownerListBean.loadResults()}"/>
</f:metadata>

<p:dataTable value="#{ownerListBean.searchResults}" var="owner"
             paginator="true" rows="5">
    <!-- カラム定義 -->
</p:dataTable>
```

**ポイント:**
- 検索フォーム（find.xhtml）は@RequestScopedでOK（ステートレス）
- リスト表示（list.xhtml）は@ViewScopedを使用（ページネーション対応）
- @ViewScopedはSerializableを実装する必要がある
- f:viewParamとf:viewActionでクエリパラメータからデータをロード

### 2. HTTP GETによる検索の実装

**問題:**
h:commandButton（POST）で検索するとURLにパラメータが含まれず、ブラウザの戻るボタンやブックマークが機能しない

**解決策:**
検索フォームでGETリクエストを使用し、検索条件をURLパラメータに含める

**find.xhtml:**
```xml
<h:form>
    <h:inputText id="lastName" value="#{ownerBean.searchLastName}"/>
    
    <!-- POSTではなく、GETリダイレクトを使う -->
    <h:commandButton value="Find Owner" action="#{ownerBean.search()}"/>
</h:form>
```

**OwnerBean.java:**
```java
@Named("ownerBean")
@RequestScoped
public class OwnerBean {
    private String searchLastName = ""; // 初期化が必要（nullだとNPE）
    
    public String search() {
        if (searchLastName == null) {
            searchLastName = "";
        }
        // GETリダイレクトでlist.xhtmlにパラメータを渡す
        return "list?faces-redirect=true&lastName=" + searchLastName;
    }
}
```

**メリット:**
- URLに検索条件が含まれる（例: `/list.xhtml?lastName=Davis`）
- ブラウザの戻るボタンで検索結果に戻れる
- URLをブックマーク可能
- ページャーでページ遷移してもパラメータが維持される

### 3. equals/hashCodeの実装

**問題:**
JSFのh:selectOneMenuでエンティティオブジェクトを選択する際、選択済みの値が正しく表示されない

**原因:**
JSFがオブジェクトの同一性を判定する際にequals/hashCodeを使用する

**解決策:**
BaseEntityにequals/hashCodeを実装

```java
@MappedSuperclass
public class BaseEntity implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BaseEntity that = (BaseEntity) o;
        return id != null && id.equals(that.id);
    }
    
    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}
```

**注意点:**
- idがnullの場合（新規エンティティ）の処理を考慮
- 継承関係を考慮（getClass()で型チェック）

---

## PrimeFacesの使用

### 1. PrimeFaces 14.0（Jakarta）のセットアップ

**pom.xml:**
```xml
<dependency>
    <groupId>org.primefaces</groupId>
    <artifactId>primefaces</artifactId>
    <version>14.0.0</version>
    <classifier>jakarta</classifier>
</dependency>
```

**重要:**
- Jakarta EE 10対応版は`jakarta`のclassifierを指定する
- classifierなしはJavax EE版（JBoss EAP 8.1では動作しない）

### 2. DataTableによるページネーション

**基本的な使用例:**
```xml
<p:dataTable value="#{ownerListBean.searchResults}" var="owner"
             paginator="true" 
             rows="5"
             paginatorPosition="bottom"
             styleClass="table table-striped">
    <p:column headerText="Name">
        <h:link outcome="details" value="#{owner.firstName} #{owner.lastName}">
            <f:param name="ownerId" value="#{owner.id}"/>
        </h:link>
    </p:column>
    <p:column headerText="Address">
        <h:outputText value="#{owner.address}"/>
    </p:column>
</p:dataTable>
```

**ポイント:**
- `paginator="true"`: ページネーションを有効化
- `rows="5"`: 1ページあたりの行数
- PrimeFacesが自動的にページング用のAJAXリクエストを処理
- @ViewScopedのBeanと組み合わせることで、ページ遷移時もデータが保持される

### 3. DatePickerの使用

**問題:**
h:inputTextでLocalDate型の日付入力は、手動入力しかできず使いにくい

**解決策:**
PrimeFacesのp:datePickerを使用

```xml
xmlns:p="http://primefaces.org/ui"

<p:datePicker id="birthDate" 
              value="#{petBean.pet.birthDate}"
              pattern="yyyy-MM-dd"
              showIcon="true"
              styleClass="form-control"
              required="true"/>
```

**特徴:**
- `showIcon="true"`: カレンダーアイコンを表示（ボタンタイプ）
- `pattern`: 日付フォーマット指定
- LocalDate型に直接バインド可能
- JavaScriptによるカレンダーUIを提供

**LocalDate型の変換:**
```xml
<!-- 表示用（h:outputText） -->
<h:outputText value="#{pet.birthDate}">
    <f:convertDateTime pattern="yyyy-MM-dd" type="localDate"/>
</h:outputText>

<!-- 入力用（p:datePicker） -->
<p:datePicker value="#{pet.birthDate}" pattern="yyyy-MM-dd"/>
```

---

## JSFコンバーター

### 1. エンティティオブジェクト用のConverter

**問題:**
h:selectOneMenuでエンティティオブジェクト（PetType）を直接バインドすると、変換エラーが発生

```
'null Converter' の値 'bird' を設定しているときに、変換エラーが発生しました。
```

**原因:**
JSFはオブジェクトと文字列の変換方法を知らない

**解決策:**
カスタムConverterを作成

```java
@FacesConverter(value = "petTypeConverter")
public class PetTypeConverter implements Converter<PetType> {
    
    @Override
    public PetType getAsObject(FacesContext context, UIComponent component, String value) {
        if (value == null || value.isEmpty() || "null".equals(value)) {
            return null;
        }
        
        // Backing BeanからpetTypesリストを取得
        PetBean petBean = context.getApplication()
            .evaluateExpressionGet(context, "#{petBean}", PetBean.class);
        
        if (petBean != null && petBean.getPetTypes() != null) {
            try {
                Integer id = Integer.valueOf(value);
                return petBean.getPetTypes().stream()
                    .filter(pt -> pt.getId().equals(id))
                    .findFirst()
                    .orElse(null);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }
    
    @Override
    public String getAsString(FacesContext context, UIComponent component, PetType value) {
        if (value == null) {
            return "";
        }
        return value.getId().toString();
    }
}
```

**XHTML:**
```xml
<h:selectOneMenu id="type" 
                 value="#{petBean.pet.type}"
                 converter="petTypeConverter">
    <f:selectItem itemLabel="Select type..." itemValue="#{null}" noSelectionOption="true"/>
    <f:selectItems value="#{petBean.petTypes}" var="petType"
                   itemLabel="#{petType.name}" itemValue="#{petType}"/>
</h:selectOneMenu>
```

**重要なポイント:**
- Converterはトランザクション外で実行されるため、EntityManagerを直接使用できない
- 代わりに、@ViewScopedのBeanに既にロード済みのリストから検索する
- IDで保存・取得する方式（getAsString/getAsObjectでIDを使用）

### 2. managed=trueとCDI Injection

**問題:**
`@FacesConverter(value = "petTypeConverter", managed = true)`でServiceをInjectすると、トランザクションエラーが発生することがある

**原因:**
Converterのライフサイクルとトランザクションのタイミングが合わない

**推奨:**
- `managed = false`（デフォルト）を使用
- Backing Beanから必要なデータを取得する方式にする

---

## CSSとレイアウト

### 1. ボタンの配置問題

**問題:**
複数のボタンを横に並べたとき、margin-topの指定により位置がずれる

```css
.btn-primary {
  margin-top: 12px;  /* この指定が問題 */
}
```

**現象:**
```xml
<h:link class="btn btn-primary">Edit Owner</h:link>
<h:link class="btn btn-success">Add New Pet</h:link>
```

Edit Ownerボタンだけが上にずれる

**解決策:**
CSSからmargin-topを削除

```css
.btn-primary {
  /* margin-top: 12px; を削除 */
  border-width: 2px;
  transition: border 0.15s;
  color: #f1f1f1;
  background: #34302D;
  border-color: #6db33f;
}
```

**ボタン間の間隔調整:**
```xml
<div class="mb-3">
    <h:link outcome="form" class="btn btn-primary">
        <f:param name="ownerId" value="#{ownerBean.owner.id}"/>
        Edit Owner
    </h:link>
    <span> </span>  <!-- スペースで間隔を確保 -->
    <h:link outcome="/pets/form" class="btn btn-success">
        <f:param name="ownerId" value="#{ownerBean.owner.id}"/>
        Add New Pet
    </h:link>
</div>
```

**ポイント:**
- ボタンごとに異なるmargin設定を避ける
- 横並びのボタンは`<span> </span>`でシンプルに間隔を確保
- 必要に応じてBootstrapのユーティリティクラス（`me-2`など）も使用可能だが、シンプルな方法を優先

### 2. フォームボタンの統一

**すべてのフォームで統一した記述:**
```xml
<!-- owners/form.xhtml -->
<div class="form-group mb-3">
    <h:commandButton value="#{ownerBean.owner.isNew() ? 'Add Owner' : 'Update Owner'}"
                     action="#{ownerBean.save()}"
                     styleClass="btn btn-primary"/>
    <span> </span>
    <h:link outcome="find" value="Cancel" styleClass="btn btn-secondary"/>
</div>

<!-- pets/form.xhtml -->
<div class="form-group mb-3">
    <h:commandButton value="#{petBean.pet.isNew() ? 'Add Pet' : 'Update Pet'}"
                     action="#{petBean.save()}"
                     styleClass="btn btn-primary"/>
    <span> </span>
    <h:link outcome="/owners/details" value="Cancel" styleClass="btn btn-secondary">
        <f:param name="ownerId" value="#{petBean.ownerId}"/>
    </h:link>
</div>

<!-- visits/form.xhtml -->
<div class="form-group mb-3">
    <h:commandButton value="Add Visit" action="#{visitBean.save()}"
                     styleClass="btn btn-primary"/>
    <span> </span>
    <h:link outcome="/owners/details" value="Cancel" styleClass="btn btn-secondary">
        <f:param name="ownerId" value="#{visitBean.ownerId}"/>
    </h:link>
</div>
```

---

## 起動とデプロイ

### 1. ホットデプロイ（開発時）

**方法:**
```bash
# WARを再ビルド
mvn package -DskipTests

# デプロイメントディレクトリにコピー
cp target/jsf-petclinic.war target/server/standalone/deployments/
```

**確認:**
```
INFO  [org.jboss.as.server] WFLYSRV0016: デプロイメント "jsf-petclinic.war" がデプロイメント "jsf-petclinic.war" に置き換えられました。
```

### 2. コンテキストパスの設定

**設定ファイル: src/main/webapp/WEB-INF/jboss-web.xml**
```xml
<?xml version="1.0" encoding="UTF-8"?>
<jboss-web xmlns="http://www.jboss.com/xml/ns/javaee"
           xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
           xsi:schemaLocation="http://www.jboss.com/xml/ns/javaee 
                               http://www.jboss.org/j2ee/schema/jboss-web_10_0.xsd">
    <context-root>/petclinic</context-root>
</jboss-web>
```

**ログで確認:**
```
INFO  [org.wildfly.extension.undertow] WFLYUT0021: 登録された web コンテキスト: '/petclinic'
```

**アクセスURL:**
- http://localhost:8080/petclinic/

---

## 参考情報

### バージョン情報

| 項目 | Spring Boot版 | JBoss EAP 8.1版 |
|------|--------------|----------------|
| Java | 17 | 21 |
| Jakarta EE | - | 10 |
| JPA | 3.1 | 3.1 |
| CDI | - | 4.0 |
| JSF | - | 4.0 (Mojarra 4.0.11) |
| Bean Validation | 3.0 | 3.0 (Hibernate Validator 8.0.2) |
| JBoss EAP | - | 8.1 Update 6.1 |
| WildFly Core | - | 27.1.10 |

### 有用なコマンド

```bash
# 利用可能なGalleon layersを確認
mvn org.jboss.galleon:galleon-maven-plugin:list-layers

# デプロイ状態確認
ls -l target/server/standalone/deployments/

# ログ確認（リアルタイム）
tail -f target/server/standalone/log/server.log

# ポート使用状況確認
netstat -ano | grep :8080

# プロセス確認
ps aux | grep standalone
```

### トラブルシューティング

#### ビルドエラー時
1. Mavenキャッシュをクリア: `rm -rf ~/.m2/repository/org/jboss/eap`
2. `-U`フラグで再ビルド: `mvn clean package -U`
3. デバッグモード: `mvn package -X`

#### 起動エラー時
1. ログを確認: `tail -100 target/server/standalone/log/server.log`
2. ポート競合確認: `netstat -ano | grep 8080`
3. デプロイ状態確認: `ls target/server/standalone/deployments/*.failed`

#### デプロイエラー時
1. `.deployed`ファイルを削除してWARを再コピー
2. サーバーを再起動
3. `standalone/tmp/`と`standalone/data/`をクリア

---

## まとめ

Spring BootからJBoss EAP 8.1への移行で特に注意すべきポイント：

### Maven/ビルド
1. **eap-maven-plugin 2.0系を使用する**（schema version 1.1.0対応）
2. **channel version 1.6.1.GA-redhat-00003を使用**

### CDI/Jakarta EE
3. **DatabaseInitializerはCDI Observerパターンを使う**（EJBレイヤー不要）
4. **BaseEntityにequals/hashCodeを実装**（JSFのオブジェクト比較に必要）

### JSF/Facelets
5. **JSFのaction属性では三項演算子を使わない**（メソッド式のみ）
6. **EL式でJava予約語を避ける**（`new` → `isNew()`）
7. **検索フォームはHTTP GETを使用**（URLにパラメータを含める）
8. **@RequestScopedと@ViewScopedを適切に使い分ける**
   - 検索フォーム: @RequestScoped
   - リスト表示（ページネーション）: @ViewScoped
9. **f:viewParamとf:viewActionでクエリパラメータを処理**

### PrimeFaces
10. **PrimeFaces 14.0にjakartaのclassifierを指定**
11. **p:datePickerでshowIcon="true"を使用**（ボタンタイプ）
12. **p:dataTableのpaginatorは@ViewScopedと組み合わせる**

### Converter
13. **エンティティ用のConverterはBacking Beanからデータを取得**（トランザクション外で実行されるため）
14. **managed=falseを使用**（CDI Injectionの問題を避ける）

### CSS/レイアウト
15. **ボタンのmargin-top指定を削除**（配置ずれを防ぐ）
16. **ボタン間の間隔は`<span> </span>`で確保**

これらのポイントを押さえることで、スムーズな移行が可能になります。
