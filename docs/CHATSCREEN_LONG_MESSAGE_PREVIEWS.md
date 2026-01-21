# ChatScreen Long Message Previews

## Overview
Added comprehensive preview functions to demonstrate how the ChatScreen UI handles long messages at various component levels. These previews help visualize text truncation and layout behavior with edge cases.

## Preview Functions Added

### 1. Component-Level Previews

#### `ChatItemInfoLongMessagePreview`
**Purpose**: Tests a moderately long message in the info component
```kotlin
lastMessage = "Hey! I wanted to let you know that I'm going to be a bit late today because of the traffic. I'll be there as soon as I can!"
```
**What it shows**: Message truncates with ellipsis after one line

#### `ChatItemInfoVeryLongMessagePreview`
**Purpose**: Tests an extremely long message
```kotlin
lastMessage = "This is an extremely long message that goes on and on and on and should definitely be truncated with an ellipsis because it contains way too much text to fit in a single line and would break the entire UI layout if we didn't handle it properly with the TextOverflow.Ellipsis property"
```
**What it shows**: Very long text is properly truncated without breaking layout

#### `ChatItemInfoLongNameAndMessagePreview`
**Purpose**: Tests worst-case scenario with both long name and long message
```kotlin
participantName = "Alexander Christopher Montgomery"
lastMessage = "This is also a very long message combined with a long name to test the worst case scenario for our UI layout"
```
**What it shows**: Both name and message truncate independently, layout remains intact

---

### 2. Card-Level Previews

#### `ChatListItemLongMessagePreview`
**Purpose**: Tests full chat item card with long message
```kotlin
fullName = "Sarah Johnson"
lastMessage = "Hey! I wanted to let you know that I'm going to be running late for our meeting today because there's unexpected traffic on the highway. I'll be there as soon as I possibly can!"
```
**What it shows**: Complete chat card with avatar, long message, timestamp, and unread badge

#### `ChatListItemLongNameAndMessagePreview`
**Purpose**: Tests chat item with both long name and message
```kotlin
fullName = "Alexander Christopher Montgomery III"
lastMessage = "This is an extremely long message that should be truncated properly because it contains way too much text to fit in a single line without breaking the UI layout completely"
```
**What it shows**: Full card handles both text overflows gracefully

#### `ChatListItemEmptyMessagePreview`
**Purpose**: Tests chat item with null message
```kotlin
lastMessage = null
```
**What it shows**: Displays "New conversation" fallback text

---

### 3. List-Level Previews

#### `ChatListLongMessagesPreview`
**Purpose**: Tests scrollable list with mixed message lengths
**Contains 5 items**:
1. Sarah Martinez - Very long traffic delay message (150+ chars)
2. Alexander Christopher Montgomery - Long project appreciation message (140+ chars)
3. Emma - Short message ("Short msg")
4. Dr. Jonathan Robert Williams Jr. - Long name + long message (180+ chars)
5. Lisa - Null message (shows "New conversation")

**What it shows**: 
- Mixed content lengths in a realistic list
- Various truncation scenarios
- Empty message handling
- Footer "Find People Nearby" CTA

---

### 4. Full Screen Previews

#### `ChatScreenContentLongMessagesPreview`
**Purpose**: Tests complete screen with realistic long messages
**Contains 5 items**:
1. **Sarah Martinez Rodriguez** - Long traffic message (170+ chars)
2. **Alex** - Very short message ("Cool!")
3. **Dr. Jonathan Robert Williams Jr.** - Long name + appreciation message (200+ chars)
4. **Maria** - Moderately long descriptive message (130+ chars)
5. **Christopher Michael Alexander** - Long name + null message

**What it shows**:
- Complete screen with header, search bar, tabs
- Realistic mix of message lengths
- Various name lengths
- Null message handling

#### `ChatScreenContentWorstCasePreview`
**Purpose**: Tests absolute worst-case scenarios
**Contains 3 items**:
1. **Alexander Christopher Montgomery Williams III** - 250+ character rambling message
2. **Dr. Elizabeth Anne Richardson-Thompson PhD** - 200+ character rescheduling message
3. **Robert** - Single emoji message ("👍")

**What it shows**:
- Maximum stress test for text overflow
- Extreme name lengths (45+ chars)
- Extreme message lengths (250+ chars)
- Emoji handling
- Layout never breaks

---

## Test Scenarios Covered

### Message Length Variations
| Scenario | Characters | Preview |
|----------|-----------|---------|
| **Empty/Null** | 0 | `ChatListItemEmptyMessagePreview` |
| **Very Short** | 1-10 | "Cool!", "👍" |
| **Short** | 10-30 | "See you tomorrow!" |
| **Medium** | 30-80 | "Hey! How are you doing?" |
| **Long** | 80-150 | Traffic delay message |
| **Very Long** | 150-200 | Project appreciation message |
| **Extreme** | 200+ | Rambling worst-case message |

### Name Length Variations
| Scenario | Characters | Preview |
|----------|-----------|---------|
| **Very Short** | 1-5 | "Alex", "Emma", "Maria" |
| **Short** | 5-15 | "John Doe", "Jane Smith" |
| **Medium** | 15-25 | "Sarah Martinez Rodriguez" |
| **Long** | 25-35 | "Dr. Jonathan Robert Williams Jr." |
| **Very Long** | 35+ | "Alexander Christopher Montgomery Williams III" |

### Combined Scenarios
| Name Length | Message Length | Preview |
|-------------|---------------|---------|
| Short | Short | ✅ `ChatScreenContentPreview` (existing) |
| Short | Long | ✅ `ChatListItemLongMessagePreview` |
| Long | Short | ✅ `ChatListLongMessagesPreview` (Emma) |
| Long | Long | ✅ `ChatItemInfoLongNameAndMessagePreview` |
| Very Long | Very Long | ✅ `ChatScreenContentWorstCasePreview` |
| Any | Null | ✅ `ChatListItemEmptyMessagePreview` |

---

## Visual Testing Checklist

Use these previews to verify:

### Layout Integrity
- ✅ Text never overflows horizontally
- ✅ Timestamp always visible on the right
- ✅ Distance indicator always visible
- ✅ Unread badge always visible
- ✅ Avatar always properly positioned
- ✅ Card borders never broken

### Text Truncation
- ✅ Names show ellipsis when truncated
- ✅ Messages show ellipsis when truncated
- ✅ Ellipsis appears at character limit, not word break
- ✅ Single line constraint maintained

### Spacing & Alignment
- ✅ Proper padding around all elements
- ✅ Consistent spacing between list items
- ✅ Proper alignment of avatar, text, and metadata
- ✅ Distance indicator properly spaced from name

### Edge Cases
- ✅ Null messages show fallback text
- ✅ Empty names handled gracefully
- ✅ Emoji messages display correctly
- ✅ Very long words don't break layout

---

## How to Use Previews

### In Android Studio / IntelliJ
1. Open `ChatScreen.kt`
2. Look for `@Preview` annotations
3. Click the preview icon in the gutter
4. View rendered preview in split pane

### Preview Names Reference
```kotlin
// Component Level
ChatItemInfoPreview                    // Normal message
ChatItemInfoLongMessagePreview         // Long message (150+ chars)
ChatItemInfoVeryLongMessagePreview     // Very long message (250+ chars)
ChatItemInfoLongNameAndMessagePreview  // Both long

// Card Level
ChatListItemPreview                    // Normal
ChatListItemLongMessagePreview         // Long message
ChatListItemLongNameAndMessagePreview  // Long name + message
ChatListItemEmptyMessagePreview        // Null message

// List Level
ChatListPreview                        // Normal mix
ChatListLongMessagesPreview            // All long messages

// Full Screen
ChatScreenContentPreview               // Normal (with long name from previous fix)
ChatScreenContentLongMessagesPreview   // Realistic mix
ChatScreenContentWorstCasePreview      // Extreme stress test
ChatScreenContentEmptyPreview          // Empty state
ChatScreenContentLoadingPreview        // Loading state
```

---

## Preview Data Guidelines

### Creating Test Data
When adding more previews, follow these patterns:

**Short Message** (< 30 chars):
```kotlin
"See you tomorrow!"
"Thanks!"
"Cool!"
```

**Medium Message** (30-80 chars):
```kotlin
"Hey! How are you doing today? Let's catch up soon!"
```

**Long Message** (80-150 chars):
```kotlin
"I wanted to let you know that I'm going to be running late for our meeting today because there's unexpected traffic on the highway."
```

**Very Long Message** (150+ chars):
```kotlin
"I really appreciate all the help you provided yesterday with the project. It made a significant difference and I couldn't have completed it without your expertise and support throughout the entire process!"
```

---

## Technical Implementation

### Key Properties Applied
All text truncation uses:
```kotlin
maxLines = 1
overflow = TextOverflow.Ellipsis
```

### Name Layout
```kotlin
Text(
    text = participantName,
    maxLines = 1,
    overflow = TextOverflow.Ellipsis,
    modifier = Modifier.weight(1f, fill = false)  // Allows truncation
)
```

### Message Layout
```kotlin
Text(
    text = lastMessage,
    maxLines = 1,
    overflow = TextOverflow.Ellipsis
)
```

---

## Compilation Status

✅ **All previews compile successfully**  
✅ **No errors or warnings** (except expected state hoisting warnings)  
✅ **Android & iOS compatible** (KMP shared code)  

---

## Related Documentation

- `CHATSCREEN_REFACTORING.md` - Original refactoring documentation
- `CHATSCREEN_LONG_NAME_FIX.md` - Long name overflow fix
- `.github/copilot-instructions.md` - Architecture guidelines

---

**Total Previews Added**: 10 new preview functions  
**Total Preview Functions**: 17 (including existing 7)  
**Test Coverage**: ✅ Empty, Short, Medium, Long, Very Long, Extreme messages  

---

**Previews ready for visual testing! 🎨**
