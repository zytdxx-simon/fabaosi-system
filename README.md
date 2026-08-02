<<<<<<< HEAD
# fabaosi-system
Full-stack Buddhist temple management platform. Spring Boot 2.7 + Vue 3 + MySQL. Features: Flexibly handle complex accommodation management businesses, EAV form engine with visual designer, HTTP Range audio streaming, dual auth pipeline (OAuth2 + mobile token), course platform with ffprobe, asset lifecycle, WeChat H5 integration. mobile-first responsive design.
=======
# Fabaosi Temple Management Platform

<p align="center">
  <img src="https://img.shields.io/badge/Spring_Boot-2.7.18-6DB33F?style=flat-square&logo=spring-boot" alt="Spring Boot">
  <img src="https://img.shields.io/badge/Vue-3.x-4FC08D?style=flat-square&logo=vue.js" alt="Vue">
  <img src="https://img.shields.io/badge/Java-8-ED8B00?style=flat-square&logo=openjdk" alt="Java">
  <img src="https://img.shields.io/badge/MySQL-5.7+-4479A1?style=flat-square&logo=mysql" alt="MySQL">
  <img src="https://img.shields.io/badge/Redis-5.0+-DC382D?style=flat-square&logo=redis" alt="Redis">
  <img src="https://img.shields.io/badge/License-Proprietary-red?style=flat-square" alt="License">
</p>

<p align="center">
  <strong>A comprehensive digital management platform engineered for Buddhist temple operations</strong><br/>
  <em>Activity management · Accommodation · Online courses · Buddhism services · Asset tracking · Dynamic forms</em>
</p>

---

## Overview

**Fabaosi Temple Management Platform** is a full-stack, production-grade enterprise application deeply customized from the [ruoyi-vue-pro](https://github.com/YunaiV/ruoyi-vue-pro) framework. It digitizes the end-to-end operational workflow of a Buddhist temple — from publishing Dharma activities and managing guest accommodations, to delivering online course content, tracking fixed assets, and coordinating volunteer recruitment.

The platform serves **10+ business domains**, supports **both desktop admin and mobile H5/WeChat clients**, and implements a **custom dual-authentication security pipeline** to bridge the gap between traditional RBAC admin access and lightweight mobile user sessions.

---

## System Architecture

### High-Level Architecture

```
┌─────────────────────────────────────────────────────────────────────┐
│                        Client Layer                                 │
│  ┌──────────────────────┐  ┌──────────────────────────────────────┐│
│  │  Admin Dashboard     │  │  Mobile H5 (WeChat / Browser)        ││
│  │  Vue 3 + Element Plus│  │  Vue 3 + Vant 4 (Responsive)        ││
│  │  Desktop-optimized   │  │  Touch-optimized, Tab navigation     ││
│  └──────────┬───────────┘  └──────────────┬───────────────────────┘│
└─────────────┼──────────────────────────────┼───────────────────────┘
              │ /admin-api/*                 │ /app-api/*
┌─────────────┼──────────────────────────────┼───────────────────────┐
│             ▼       API Gateway Layer       ▼                      │
│  ┌─────────────────────────────────────────────────────────────────┐│
│  │  Spring Security Filter Chain (Custom Dual-Pipeline)           ││
│  │  ┌─────────────────────────┐  ┌──────────────────────────────┐ ││
│  │  │ Admin Token Filter      │  │ Mobile Token Filter           │ ││
│  │  │ (OAuth2 Bearer Token)   │  │ (fabao_token + Auto-Renewal) │ ││
│  │  └─────────────────────────┘  └──────────────────────────────┘ ││
│  │  UserType Ignore Filter → Path-based auth context resolution   ││
│  └─────────────────────────────────────────────────────────────────┘│
└─────────────────────────────┬───────────────────────────────────────┘
                              │
┌─────────────────────────────┼───────────────────────────────────────┐
│                     Business Service Layer                          │
│  ┌─────────────────────────────────────────────────────────────────┐│
│  │  qinlan-module-fabaosi (Custom Business Module)                ││
│  │                                                                ││
│  │  ┌──────────┐ ┌──────────────┐ ┌────────┐ ┌────────────────┐  ││
│  │  │ Activity │ │ Accommodation│ │ Course │ │ Buddhism Service│  ││
│  │  │ & Form   │ │ (4-level)    │ │ & Train│ │ & Finance      │  ││
│  │  │ Engine   │ │              │ │ ing    │ │                │  ││
│  │  └──────────┘ └──────────────┘ └────────┘ └────────────────┘  ││
│  │  ┌──────────┐ ┌──────────────┐ ┌────────┐ ┌────────────────┐  ││
│  │  │ Fixed    │ │ Material &   │ │ Event  │ │ Volunteer &    │  ││
│  │  │ Asset    │ │ Warehouse    │ │ Record │ │ Recruitment    │  ││
│  │  └──────────┘ └──────────────┘ └────────┘ └────────────────┘  ││
│  └─────────────────────────────────────────────────────────────────┘│
└─────────────────────────────┬───────────────────────────────────────┘
                              │
┌─────────────────────────────┼───────────────────────────────────────┐
│                   Framework & Infrastructure Layer                   │
│  ┌────────────┐ ┌──────────┐ ┌──────────┐ ┌────────┐ ┌──────────┐ │
│  │ MyBatis    │ │ Redis /  │ │ Multi-   │ │ Quartz │ │ File     │ │
│  │ Plus       │ │ Redisson │ │ Tenant   │ │ Jobs   │ │ Storage  │ │
│  └────────────┘ └──────────┘ └──────────┘ └────────┘ └──────────┘ │
│  ┌────────────┐ ┌──────────┐ ┌──────────┐ ┌────────────────────┐   │
│  │ Excel      │ │ Security │ │ WebSocket│ │ IP / Tenant / MQ   │   │
│  │ (FastExcel)│ │ & Audit  │ │          │ │ Starters             │   │
│  └────────────┘ └──────────┘ └──────────┘ └────────────────────┘   │
└─────────────────────────────┬───────────────────────────────────────┘
                              │
              ┌───────────────┼───────────────┐
              ▼               ▼               ▼
          ┌──────┐      ┌─────────┐    ┌──────────┐
          │MySQL │      │ Redis   │    │ File Sys │
          │5.7+  │      │ 5.0+    │    │ (Local)  │
          └──────┘      └─────────┘    └──────────┘
```

### Module Dependency Graph

```
yudao-server (Bootstrap Container)
├── qinlan-module-fabaosi        ← Core business module (all custom code)
├── yudao-module-system          ← User, Role, Permission, Tenant, Dict
├── yudao-module-infra           ← File Storage, Code Gen, Config, Job
└── yudao-module-mp              ← WeChat Official Account Integration

yudao-framework (Starter Collection)
├── yudao-spring-boot-starter-web
├── yudao-spring-boot-starter-security
├── yudao-spring-boot-starter-mybatis
├── yudao-spring-boot-starter-redis
├── yudao-spring-boot-starter-biz-tenant
├── yudao-spring-boot-starter-biz-data-permission
├── yudao-spring-boot-starter-excel
├── yudao-spring-boot-starter-job
├── yudao-spring-boot-starter-protection
├── yudao-spring-boot-starter-mq
└── yudao-spring-boot-starter-websocket
```

---

## Key Features

### 1. Activity Management & Dynamic Form Engine

- **Multi-type activity publishing**: Dharma assemblies, meditation retreats, cultural events, charity activities
- **Visual form designer**: Drag-and-drop field palette → design canvas → field settings panel (3-pane layout)
- **EAV (Entity-Attribute-Value) data model**: `Form → FormField → FormSubmission → FormSubmissionValue` — supports unlimited field types without schema changes
- **Reusable field definitions**: Define fields once, reference across multiple forms
- **Form-to-activity binding**: Each activity can attach a custom registration form
- **Submission workflow**: Submit → Review → Approve/Reject → Statistics
- **Blacklist integration**: Automatic blocking of blacklisted users (by name OR phone) during submission
- **QR code generation**: Per-activity QR codes for offline promotion

### 2. Accommodation Management (4-Level Hierarchical System)

The most architecturally complex module — manages temple lodging with hotel-grade precision:

```
Room Type (e.g., "Male Monastics Hall")
  └── Building (e.g., "West Pavilion")
       └── Unit (e.g., "Unit 1")
            └── Room (e.g., "101")
                 └── Bed (e.g., "Bed 1", with position: upper/lower)
```

- **Dynamic hierarchical tree navigation**: Left-panel tree with inline CRUD actions at each level
- **Multi-level bed mounting**: Beds can be attached at Room, Unit, Building, or RoomType level
- **Automatic bed path calculation**: `BedPathCalculator` traverses the hierarchy upward to build human-readable paths (e.g., "Female Layperson Hall / West Pavilion / Unit 1 / 101 / Bed 2")
- **Gender inheritance**: Beds auto-inherit gender constraints from their parent node
- **Real-time room status dashboard**: Color-coded grid showing bed states (Vacant/Occupied/Dirty/Reserved/Disabled) across all rooms
- **Daily snapshot system**: Scheduled job (`RoomDailySnapshotJob`) generates daily statistical snapshots; historical queries read from snapshots, today's data computed in real-time
- **Monthly statistics**: Aggregated dashboard showing daily counts of monks/laity by gender, with drill-down to resident details
- **Check-in/Check-out workflow**: Full order lifecycle (Reserved → Checked In → Checked Out / Cancelled / Voided)
- **Bed occupancy tracking**: Complete audit trail with check-in time, expected/actual checkout, temporary leave tracking
- **Bed swap support**: Bidirectional order synchronization when swapping beds between residents
- **Time-overlap conflict detection**: Prevents double-booking with dual-source overlap checking
- **Excel export**: Room status reports and resident lists exportable to formatted Excel

### 3. Online Course Platform

- **Course management**: Multi-type courses (audio/video/text) with cover images, tags, and sort ordering
- **Course collections**: Curated playlists grouping related courses, with drag-and-drop reordering (Vue Draggable)
- **Training class binding**: Courses linked to training programs with open/enrollment-closed status
- **Audio duration auto-detection**: Backend `ffprobe` integration for VBR MP3 files — writes content to temp file, runs ffprobe, extracts precise duration in seconds
- **HTTP Range streaming**: Custom `AudioStreamController` supports 206 Partial Content responses with 64KB buffer streaming — enables instant seek on mobile without full download
- **Document conversion**: `DocumentConverterUtil` converts Word (.docx) and PowerPoint (.pptx) to PDF using Apache POI + iText, with Chinese font support
- **Study records & view tracking**: Per-user progress tracking with click/view counts
- **Mobile-optimized course list**: Tag-based filtering, keyword search, infinite scroll with Vant `van-list`, localStorage caching (30-day TTL)

### 4. Buddhism Services

- **Buddhism activity management**: Dharma events with financial information tracking (toggle-able)
- **Buddhism service registration**: Public registration with custom form submissions
- **Finance tracking**: Per-activity financial records with dedicated management interface

### 5. Fixed Asset & Warehouse Management

- **Fixed asset lifecycle**: Purchase → In Service → Changed → Disposed, with full change history
- **Excel bulk import**: Smart parser that skips non-data sheets, auto-maps columns, handles category/dept/location resolution
- **Asset change tracking**: Every modification (quantity, location, status, category) recorded with before/after snapshots
- **Hierarchical classification**: Asset categories, departments, and locations as independent tree structures
- **Material management**: Category-based material tracking with inbound/outbound flows
- **Warehouse operations**: Stock management, inventory checks with item-level reconciliation
- **Change type enum system**: Semantic string enums (e.g., `TRANSFER`, `SCRAP`, `REPAIR`) instead of magic numbers

### 6. Event Recording & Statistics

- **Temple event log**: Record significant daily events with date, category, and description
- **Auto week calculation**: Weekday and week-number automatically computed from event date
- **Statistical views**: Weekly/monthly/annual aggregation with trend visualization
- **Excel import**: Batch import events from spreadsheets

### 7. User & Authentication System

- **Dual user model**: Admin users (RBAC) + Mobile app users (lightweight token-based)
- **Mobile registration**: Phone number + SMS verification code, with profile fields (name, gender, education, native place, address)
- **WeChat OAuth**: WeChat Official Account authorization for in-app browser access
- **Token auto-renewal**: 365-day sliding window — token renewed on every API call
- **Multi-source token extraction**: Header (`X-Fabao-Token`) → Cookie (`fabao_token`) → Authorization Bearer
- **User audit workflow**: Pending → Approved/Rejected registration status
- **Blacklist management**: Global and per-business-type blacklists with name+phone OR matching

### 8. Volunteer & Recruitment Management

- **Volunteer recruitment**: Position-based recruitment with custom requirements
- **Application review**: Submission list with approve/reject workflow
- **Recruitment types**: Distinguished by role (e.g., `RecruitTypeEnum`)

---

## Architecture Design Highlights

### 1. Custom Dual-Pipeline Security Architecture

The most significant architectural challenge — bridging two fundamentally different authentication models within a single Spring Security configuration:

```
Request → FabaosiUserTypeIgnoreFilter (HIGHEST_PRECEDENCE)
              │ Sets userType=ALL for /app-api/fabaosi/mobile-* paths
              ▼
         Spring Security Filter Chain
              │
              ├── FabaosiAppUserTokenFilter (Custom mobile token auth)
              │     Extracts fabao_token → validates → auto-renews → sets LoginUser
              │
              └── TokenAuthenticationFilter (Standard admin OAuth2)
                    Validates Bearer token → sets LoginUser with full RBAC context
```

**Key design decisions:**
- `FabaosiUserTypeIgnoreFilter` runs BEFORE Spring Security's `DelegatingFilterProxy`, using `getRequestURI()` (not `getServletPath()`) to correctly match paths in embedded Tomcat
- Mobile API security chain (`/app-api/fabaosi/**`) is configured with `HIGHEST_PRECEDENCE` and `permitAll()` — actual authorization is handled at the Service layer
- Token auto-renewal ensures WeChat in-app sessions survive browser close/reopen without re-login

### 2. Hierarchical Accommodation Domain Model

The accommodation system uses a **polymorphic parent-child hierarchy** where beds can be mounted at any of 4 levels:

```java
BedDO.parentType → BedParentTypeEnum (ROOM | UNIT | BUILDING | ROOM_TYPE)
BedDO.parentId   → ID of the parent entity at that level
```

`BedPathCalculator` implements a **bottom-up traversal algorithm** that walks the entity graph from bed → room → unit → building → roomType, collecting path segments and reversing them for display. This design allows the same bed management logic to work regardless of the physical building structure.

### 3. EAV Dynamic Form Engine

Instead of creating new database tables for each form type, the system uses an Entity-Attribute-Value pattern:

```
FormDO (form metadata)
  ├── FormFieldDO (form-field associations with sort order)
  │     └── FormFieldDefDO (field definition: type, options, validation rules)
  └── FormSubmissionDO (user submission with biz_type, status, activity linkage)
        └── FormSubmissionValueDO (individual field values per submission)
```

This enables:
- Zero-schema-change form creation
- Multiple business types (activity registration, accommodation request, feedback, zhunian) sharing the same engine
- Admin-side visual form designer with drag-and-drop canvas
- Excel export of submission data with dynamic column mapping

### 4. Audio Streaming with HTTP Range Support

Custom `AudioStreamController` implementing partial content delivery:

```
Client → GET /audio/stream?path=xxx (Range: bytes=102400-204799)
Server → 206 Partial Content
         Content-Range: bytes 102400-204799/5242880
         Content-Length: 102400
         [64KB buffer stream via RandomAccessFile]
```

This solves the mobile UX problem of waiting for full file download before seeking. Combined with backend `ffprobe` duration detection, the frontend can display accurate progress bars immediately.

### 5. Room Status Snapshot System

A **CQRS-inspired pattern** for the room dashboard:

- **Write model**: Real-time mutations (check-in, check-out, bed swap) update operational tables
- **Read model**: `RoomDailySnapshotJob` runs at 00:05 daily, materializing the previous day's statistics into `room_daily_snapshot` and `daily_stats_summary` tables
- **Query strategy**: Historical dates read from snapshot tables (fast); today computed in real-time by aggregating live data
- **Manual refresh**: Admin can trigger on-demand snapshot regeneration for any date

### 6. String-Based Enum System (No Magic Numbers)

All business states use semantic string constants stored in the database:

```java
// BedStatusEnum
String VACANT = "VACANT";      // Not "0"
String OCCUPIED = "OCCUPIED";  // Not "1"
String RESERVED = "RESERVED";  // Not "2"

// CheckinOrderStatusEnum
String CHECKED_IN = "CHECKED_IN";
String CANCELLED = "CANCELLED";
```

This ensures database readability, simplifies debugging, and eliminates ambiguity in status transitions.

---

## Technology Stack

### Backend

| Technology | Version | Purpose |
|---|---|---|
| Java | 8 | Runtime (JDK 8 compatibility) |
| Spring Boot | 2.7.18 | Application framework |
| Spring Security | 5.7.11 | Authentication & authorization |
| MyBatis Plus | 3.5.7 | ORM with enhanced CRUD |
| MySQL | 5.7 / 8.0+ | Primary database |
| Redis + Redisson | 5.0+ / 3.32.0 | Caching & distributed locks |
| Druid | 1.2.23 | Connection pool & SQL monitoring |
| MapStruct | 1.6.3 | Type-safe bean mapping |
| Lombok | 1.18.42 | Boilerplate reduction |
| SpringDoc | 1.7.0 | OpenAPI 3 documentation |
| Apache POI | 5.2.3 | Excel/Word/PPT parsing |
| iText | 5.5.13.3 | PDF generation |
| FastExcel | - | High-performance Excel I/O |
| FFmpeg (ffprobe) | - | Audio duration detection |
| Quartz | - | Scheduled job execution |

### Frontend (Admin)

| Technology | Purpose |
|---|---|
| Vue 3 (Composition API) | UI framework |
| Element Plus | Desktop component library |
| Vue Router | Client-side routing |
| Pinia / Vuex | State management |
| Axios | HTTP client with interceptors |
| Vite | Build tool |
| Vue Draggable | Drag-and-drop list ordering |

### Frontend (Mobile)

| Technology | Purpose |
|---|---|
| Vue 3 | UI framework |
| Vant 4 | Mobile component library |
| Responsive CSS | Adaptive layouts |
| localStorage + TTL | Client-side caching |
| Cookie + Header | Dual token persistence |

---

## Project Structure

```
ruoyi-vue-pro/
├── qinlan-module-fabaosi/              # ★ Core business module
│   └── src/main/java/com/qinlan/module/fabaosi/
│       ├── controller/
│       │   ├── admin/                  # Admin REST APIs (13 sub-modules)
│       │   │   ├── accommodation/      # Bed, Room, Building, Checkin, Audit...
│       │   │   ├── activity/           # Activity CRUD & submission
│       │   │   ├── course/             # Course & collection management
│       │   │   ├── fixedasset/         # Fixed asset lifecycle
│       │   │   ├── form/               # Dynamic form designer
│       │   │   ├── material*/          # Material & warehouse ops
│       │   │   └── ...
│       │   └── app/                    # Mobile REST APIs
│       │       ├── activity/           # Mobile activity browsing
│       │       ├── audio/              # HTTP Range streaming
│       │       ├── course/             # Mobile course & study
│       │       ├── user/               # Mobile auth & profile
│       │       ├── wxauth/             # WeChat OAuth
│       │       └── ...
│       ├── service/                    # Business logic (30+ service impls)
│       │   ├── accommodation/          # 11 sub-services (bed, room, audit...)
│       │   ├── course/                 # Course, Collection, Tag, StudyRecord
│       │   ├── formsubmission/         # EAV form engine (3000+ lines)
│       │   ├── fixedasset/             # Asset CRUD + Excel import
│       │   └── ...
│       ├── dal/                        # Data access layer
│       │   ├── dataobject/             # 40+ DO entities
│       │   └── mysql/                  # MyBatis Plus mappers
│       ├── enums/                      # 16 string-based enum definitions
│       ├── framework/                  # Custom framework extensions
│       │   ├── security/               # Dual-pipeline auth filters
│       │   ├── jackson/                # Flexible date deserializer
│       │   └── web/                    # Global date converter
│       ├── job/                        # Scheduled tasks (snapshot job)
│       └── util/                       # Audio duration, document conversion
│
├── yudao-ui-admin-vue3/                # Frontend application
│   └── src/
│       ├── views/fabaosi/              # ★ 108 Vue components
│       │   ├── accommodation/          # Room status, bed management, audit
│       │   ├── mobile-activity/        # Mobile H5 pages (Vant-based)
│       │   ├── course/                 # Course admin with audio detection
│       │   ├── form/                   # Visual form designer
│       │   ├── fixedAsset/             # Asset management with import
│       │   └── ...
│       └── api/fabaosi/                # 50 API modules (TypeScript)
│
├── yudao-framework/                    # Base framework (15 starters)
├── yudao-module-system/                # User, Role, Permission, Tenant
├── yudao-module-infra/                 # File, Config, Code Gen, Job
├── yudao-module-mp/                    # WeChat integration
├── yudao-server/                       # Bootstrap container
└── sql/thisproject/                    # 150+ SQL migration scripts
```

---

## Database Schema (Key Tables)

| Domain | Tables | Description |
|---|---|---|
| **Accommodation** | `fabaosi_building`, `fabaosi_unit`, `fabaosi_room`, `fabaosi_bed`, `fabaosi_bed_occupancy`, `fabaosi_resident`, `fabaosi_checkin_order`, `fabaosi_room_type`, `room_daily_snapshot`, `daily_stats_summary` | 4-level hierarchy with occupancy tracking |
| **Activity & Form** | `fabaosi_activity`, `fabaosi_form`, `fabaosi_form_field`, `fabaosi_form_submission`, `fabaosi_form_submission_value`, `fabaosi_form_field_def` | Dynamic form engine with EAV pattern |
| **Course** | `fabaosi_course`, `fabaosi_course_collection`, `fabaosi_course_collection_course`, `fabaosi_course_tag`, `fabaosi_course_study_record`, `fabaosi_course_view_record` | Course platform with collections |
| **Asset & Material** | `fabaosi_fixed_asset`, `fabaosi_fixed_asset_change`, `fabaosi_fixed_asset_category`, `fabaosi_fixed_asset_dept`, `fabaosi_fixed_asset_location`, `fabaosi_material_inbound`, `fabaosi_material_outbound`, `fabaosi_warehouse`, `fabaosi_inventory_check` | Full asset lifecycle |
| **User** | `fabaosi_app_user`, `fabaosi_app_user_token`, `fabaosi_blacklist` | Dual auth + blacklist |
| **Buddhism** | `fabaosi_buddhism`, `fabaosi_buddhism_activity`, `fabaosi_finance_info` | Dharma services |
| **Other** | `fabaosi_training`, `fabaosi_recruitment`, `fabaosi_volunteer_recruit`, `fabaosi_event_record`, `fabaosi_message`, `fabaosi_wechat_link` | Supporting modules |

---

## Customization Challenges & Solutions

### Challenge 1: WeChat Browser Session Persistence

**Problem**: WeChat's in-app browser aggressively clears cookies on close, destroying user sessions.

**Solution**: Triple-redundancy token strategy:
1. `X-Fabao-Token` custom header (set by JS, survives cookie cleanup)
2. `fabao_token` cookie (fallback for non-WeChat browsers)
3. `Authorization: Bearer` standard header
4. 365-day sliding window with auto-renewal on every request
5. `check-status` API endpoint to reconstruct localStorage from token

### Challenge 2: VBR MP3 Duration Detection

**Problem**: Variable Bit Rate MP3 files report incorrect duration via browser `Audio.duration` (often `Infinity`).

**Solution**: Backend `ffprobe` pipeline:
1. Receive uploaded file content as byte array
2. Write to OS temp file
3. Execute `ffprobe -v quiet -show_entries format=duration`
4. Parse output with regex extraction
5. Delete temp file in `finally` block
6. For local files: zero-copy path-based detection (no memory overhead for 200MB+ files)

### Challenge 3: Bed Swap with Bidirectional Consistency

**Problem**: When two residents swap beds, both orders and occupancy records must update atomically.

**Solution**: `@Transactional` service method that:
1. Validates both beds and orders exist with correct status
2. Creates new occupancy records for the swap
3. Updates bed status on both sides
4. Closes old occupancy records with `CHECKED_OUT` status
5. All within a single transaction with rollback on any failure

### Challenge 4: Dynamic Form with Multiple Business Types

**Problem**: Activity registration, accommodation requests, feedback, and zhunian all need different form fields but share the same submission workflow.

**Solution**: `biz_type` discriminator on `FormSubmissionDO` — the `FormSubmissionServiceImpl` (3000+ lines) routes logic based on business type, with shared submission/approval/rejection infrastructure and type-specific validation and export logic.

### Challenge 5: Room Status Dashboard Performance

**Problem**: Real-time aggregation of bed status across hundreds of rooms is too slow for dashboard rendering.

**Solution**: CQRS-inspired snapshot pattern:
- Historical data served from pre-computed `room_daily_snapshot` table
- Today's data computed in real-time via optimized queries
- Scheduled job generates snapshots at 00:05 daily
- Manual refresh available for on-demand regeneration

---

## Quick Start

### Prerequisites

- JDK 8+
- MySQL 5.7+
- Redis 5.0+
- Node.js 16+ / pnpm
- Maven 3.6+
- FFmpeg (for audio duration detection)

### Backend

```bash
# 1. Clone the repository
git clone <repository-url>

# 2. Initialize database
mysql -u root -p < sql/thisproject/fabaosi-init.sql

# 3. Configure application
# Edit yudao-server/src/main/resources/application-local.yaml
# Set database connection, Redis connection, file storage path

# 4. Build & run
cd yudao-server
mvn clean package -DskipTests
java -jar target/yudao-server.jar
```

### Frontend

```bash
cd yudao-ui-admin-vue3

# Install dependencies
pnpm install

# Start dev server
pnpm run dev
```

### Mobile Access

- **Browser**: Navigate to the frontend URL (responsive design auto-detects mobile)
- **WeChat**: Configure Official Account menu to point to the H5 entry URL
- **QR Code**: Each activity generates a scannable QR code for direct access

---

## Development Conventions

| Convention | Rule |
|---|---|
| Status fields | String enums only (e.g., `"VACANT"`, `"CHECKED_IN"`). **No magic numbers.** |
| Page size limit | Maximum `pageSize = 200` for all list APIs |
| Backend code | `qinlan-module-fabaosi/` only |
| Frontend code | `yudao-ui-admin-vue3/src/views/fabaosi/` |
| Multi-tenant | DO classes extend `TenantBaseDO` |
| Date handling | Flexible deserializer supports both `yyyy-MM-dd HH:mm:ss` and `yyyy-MM-dd` |
| Error codes | Centralized in `ErrorCodeConstants` |

---

## License

This project is **proprietary software** developed for Fabaosi Temple. All source code and business logic are internal assets. Unauthorized redistribution is prohibited.
>>>>>>> master
