package com.petal.browser.ui.kit

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.*
import androidx.compose.material.icons.automirrored.rounded.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

/**
 * Unified solid-rounded icon registry and size tokens for Petal, modelled on SpectraIcons.
 */
val LocalPetalIconStyleSolid = compositionLocalOf { true }

object PetalIcons {
    // Standardized icon size tokens (5 tokens)
    val SizeXs = 16.dp
    val SizeSm = 20.dp
    val SizeMd = 24.dp
    val SizeLg = 28.dp
    val SizeXl = 32.dp

    val Accessibility: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Accessibility else Icons.Outlined.Accessibility
    val AccountCircle: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.AccountCircle else Icons.Outlined.AccountCircle
    val Add: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Add else Icons.Outlined.Add
    val AddCircle: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.AddCircle else Icons.Outlined.AddCircle
    val AddCircleOutline: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.AddCircleOutline else Icons.Outlined.AddCircleOutline
    val AddPhotoAlternate: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.AddPhotoAlternate else Icons.Outlined.AddPhotoAlternate
    val Air: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Air else Icons.Outlined.Air
    val Alarm: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Alarm else Icons.Outlined.Alarm
    val Album: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Album else Icons.Outlined.Album
    val AllInclusive: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.AllInclusive else Icons.Outlined.AllInclusive
    val AltRoute: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.AltRoute else Icons.Outlined.AltRoute
    val Analytics: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Analytics else Icons.Outlined.Analytics
    val Android: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Android else Icons.Outlined.Android
    val Animation: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Animation else Icons.Outlined.Animation
    val AppShortcut: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.AppShortcut else Icons.Outlined.AppShortcut
    val Apps: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Apps else Icons.Outlined.Apps
    val Archive: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Archive else Icons.Outlined.Archive
    val ArrowDownward: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.ArrowDownward else Icons.Outlined.ArrowDownward
    val ArrowDropDown: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.ArrowDropDown else Icons.Outlined.ArrowDropDown
    val ArrowOutward: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.ArrowOutward else Icons.Outlined.ArrowOutward
    val ArrowUpward: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.ArrowUpward else Icons.Outlined.ArrowUpward
    val Article: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Article else Icons.Outlined.Article
    val AspectRatio: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.AspectRatio else Icons.Outlined.AspectRatio
    val Attachment: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Attachment else Icons.Outlined.Attachment
    val AudioFile: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.AudioFile else Icons.Outlined.AudioFile
    val Audiotrack: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Audiotrack else Icons.Outlined.Audiotrack
    val AutoAwesome: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.AutoAwesome else Icons.Outlined.AutoAwesome
    val AutoFixHigh: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.AutoFixHigh else Icons.Outlined.AutoFixHigh
    val AutoStories: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.AutoStories else Icons.Outlined.AutoStories
    val Autorenew: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Autorenew else Icons.Outlined.Autorenew
    val Backup: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Backup else Icons.Outlined.Backup
    val Balance: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Balance else Icons.Outlined.Balance
    val BatteryAlert: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.BatteryAlert else Icons.Outlined.BatteryAlert
    val Bedtime: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Bedtime else Icons.Outlined.Bedtime
    val Block: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Block else Icons.Outlined.Block
    val Bluetooth: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Bluetooth else Icons.Outlined.Bluetooth
    val BlurCircular: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.BlurCircular else Icons.Outlined.BlurCircular
    val BlurOn: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.BlurOn else Icons.Outlined.BlurOn
    val Bolt: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Bolt else Icons.Outlined.Bolt
    val Bookmark: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Bookmark else Icons.Outlined.Bookmark
    val BookmarkAdd: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.BookmarkAdd else Icons.Outlined.BookmarkAdd
    val BookmarkBorder: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.BookmarkBorder else Icons.Outlined.BookmarkBorder
    val BookmarkRemove: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.BookmarkRemove else Icons.Outlined.BookmarkRemove
    val Bookmarks: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Bookmarks else Icons.Outlined.Bookmarks
    val BrightnessAuto: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.BrightnessAuto else Icons.Outlined.BrightnessAuto
    val BrightnessHigh: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.BrightnessHigh else Icons.Outlined.BrightnessHigh
    val BrightnessLow: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.BrightnessLow else Icons.Outlined.BrightnessLow
    val BrightnessMedium: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.BrightnessMedium else Icons.Outlined.BrightnessMedium
    val BrokenImage: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.BrokenImage else Icons.Outlined.BrokenImage
    val BubbleChart: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.BubbleChart else Icons.Outlined.BubbleChart
    val BugReport: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.BugReport else Icons.Outlined.BugReport
    val Build: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Build else Icons.Outlined.Build
    val Cached: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Cached else Icons.Outlined.Cached
    val CalendarMonth: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.CalendarMonth else Icons.Outlined.CalendarMonth
    val Call: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Call else Icons.Outlined.Call
    val Camera: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Camera else Icons.Outlined.Camera
    val CameraAlt: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.CameraAlt else Icons.Outlined.CameraAlt
    val Cameraswitch: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Cameraswitch else Icons.Outlined.Cameraswitch
    val Cast: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Cast else Icons.Outlined.Cast
    val Category: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Category else Icons.Outlined.Category
    val CenterFocusWeak: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.CenterFocusWeak else Icons.Outlined.CenterFocusWeak
    val ChatBubbleOutline: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.ChatBubbleOutline else Icons.Outlined.ChatBubbleOutline
    val Check: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Check else Icons.Outlined.Check
    val CheckBoxOutlineBlank: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.CheckBoxOutlineBlank else Icons.Outlined.CheckBoxOutlineBlank
    val CheckCircle: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.CheckCircle else Icons.Outlined.CheckCircle
    val CheckCircleOutline: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.CheckCircleOutline else Icons.Outlined.CheckCircleOutline
    val ChevronLeft: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.ChevronLeft else Icons.Outlined.ChevronLeft
    val ChevronRight: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.ChevronRight else Icons.Outlined.ChevronRight
    val ChromeReaderMode: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.ChromeReaderMode else Icons.Outlined.ChromeReaderMode
    val CleaningServices: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.CleaningServices else Icons.Outlined.CleaningServices
    val Clear: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Clear else Icons.Outlined.Clear
    val ClearAll: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.ClearAll else Icons.Outlined.ClearAll
    val Close: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Close else Icons.Outlined.Close
    val CloseFullscreen: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.CloseFullscreen else Icons.Outlined.CloseFullscreen
    val ClosedCaption: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.ClosedCaption else Icons.Outlined.ClosedCaption
    val CloudDownload: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.CloudDownload else Icons.Outlined.CloudDownload
    val CloudQueue: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.CloudQueue else Icons.Outlined.CloudQueue
    val CloudSync: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.CloudSync else Icons.Outlined.CloudSync
    val CloudUpload: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.CloudUpload else Icons.Outlined.CloudUpload
    val Code: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Code else Icons.Outlined.Code
    val CodeOff: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.CodeOff else Icons.Outlined.CodeOff
    val Coffee: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Coffee else Icons.Outlined.Coffee
    val CollectionsBookmark: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.CollectionsBookmark else Icons.Outlined.CollectionsBookmark
    val ColorLens: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.ColorLens else Icons.Outlined.ColorLens
    val Computer: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Computer else Icons.Outlined.Computer
    val Construction: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Construction else Icons.Outlined.Construction
    val Contacts: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Contacts else Icons.Outlined.Contacts
    val ContentCopy: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.ContentCopy else Icons.Outlined.ContentCopy
    val ContentCut: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.ContentCut else Icons.Outlined.ContentCut
    val ContentPaste: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.ContentPaste else Icons.Outlined.ContentPaste
    val ContentPasteGo: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.ContentPasteGo else Icons.Outlined.ContentPasteGo
    val Contrast: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Contrast else Icons.Outlined.Contrast
    val Cookie: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Cookie else Icons.Outlined.Cookie
    val CreateNewFolder: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.CreateNewFolder else Icons.Outlined.CreateNewFolder
    val Crop: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Crop else Icons.Outlined.Crop
    val CropFree: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.CropFree else Icons.Outlined.CropFree
    val DarkMode: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.DarkMode else Icons.Outlined.DarkMode
    val DashboardCustomize: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.DashboardCustomize else Icons.Outlined.DashboardCustomize
    val DataUsage: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.DataUsage else Icons.Outlined.DataUsage
    val Delete: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Delete else Icons.Outlined.Delete
    val DeleteForever: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.DeleteForever else Icons.Outlined.DeleteForever
    val DeleteOutline: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.DeleteOutline else Icons.Outlined.DeleteOutline
    val DeleteSweep: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.DeleteSweep else Icons.Outlined.DeleteSweep
    val Description: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Description else Icons.Outlined.Description
    val Deselect: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Deselect else Icons.Outlined.Deselect
    val DesignServices: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.DesignServices else Icons.Outlined.DesignServices
    val DesktopWindows: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.DesktopWindows else Icons.Outlined.DesktopWindows
    val DeveloperMode: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.DeveloperMode else Icons.Outlined.DeveloperMode
    val Devices: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Devices else Icons.Outlined.Devices
    val Dns: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Dns else Icons.Outlined.Dns
    val DocumentScanner: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.DocumentScanner else Icons.Outlined.DocumentScanner
    val Done: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Done else Icons.Outlined.Done
    val DoneAll: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.DoneAll else Icons.Outlined.DoneAll
    val Download: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Download else Icons.Outlined.Download
    val DownloadDone: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.DownloadDone else Icons.Outlined.DownloadDone
    val Downloading: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Downloading else Icons.Outlined.Downloading
    val Draw: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Draw else Icons.Outlined.Draw
    val DriveFileMove: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.DriveFileMove else Icons.Outlined.DriveFileMove
    val Eco: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Eco else Icons.Outlined.Eco
    val Edit: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Edit else Icons.Outlined.Edit
    val EditNote: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.EditNote else Icons.Outlined.EditNote
    val Email: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Email else Icons.Outlined.Email
    val EmojiEvents: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.EmojiEvents else Icons.Outlined.EmojiEvents
    val EnhancedEncryption: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.EnhancedEncryption else Icons.Outlined.EnhancedEncryption
    val Equalizer: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Equalizer else Icons.Outlined.Equalizer
    val Error: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Error else Icons.Outlined.Error
    val ErrorOutline: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.ErrorOutline else Icons.Outlined.ErrorOutline
    val Event: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Event else Icons.Outlined.Event
    val ExitToApp: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.ExitToApp else Icons.Outlined.ExitToApp
    val ExpandLess: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.ExpandLess else Icons.Outlined.ExpandLess
    val ExpandMore: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.ExpandMore else Icons.Outlined.ExpandMore
    val Explore: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Explore else Icons.Outlined.Explore
    val Extension: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Extension else Icons.Outlined.Extension
    val ExtensionOff: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.ExtensionOff else Icons.Outlined.ExtensionOff
    val FactCheck: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.FactCheck else Icons.Outlined.FactCheck
    val FastForward: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.FastForward else Icons.Outlined.FastForward
    val FastRewind: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.FastRewind else Icons.Outlined.FastRewind
    val Favorite: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Favorite else Icons.Outlined.Favorite
    val FavoriteBorder: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.FavoriteBorder else Icons.Outlined.FavoriteBorder
    val Feed: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Feed else Icons.Outlined.Feed
    val FileDownload: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.FileDownload else Icons.Outlined.FileDownload
    val FileOpen: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.FileOpen else Icons.Outlined.FileOpen
    val FileUpload: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.FileUpload else Icons.Outlined.FileUpload
    val FilterCenterFocus: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.FilterCenterFocus else Icons.Outlined.FilterCenterFocus
    val FilterList: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.FilterList else Icons.Outlined.FilterList
    val FilterListOff: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.FilterListOff else Icons.Outlined.FilterListOff
    val FilterNone: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.FilterNone else Icons.Outlined.FilterNone
    val FindInPage: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.FindInPage else Icons.Outlined.FindInPage
    val Fingerprint: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Fingerprint else Icons.Outlined.Fingerprint
    val FitScreen: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.FitScreen else Icons.Outlined.FitScreen
    val Flag: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Flag else Icons.Outlined.Flag
    val FlashlightOff: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.FlashlightOff else Icons.Outlined.FlashlightOff
    val FlashlightOn: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.FlashlightOn else Icons.Outlined.FlashlightOn
    val Folder: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Folder else Icons.Outlined.Folder
    val FolderCopy: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.FolderCopy else Icons.Outlined.FolderCopy
    val FolderOff: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.FolderOff else Icons.Outlined.FolderOff
    val FolderOpen: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.FolderOpen else Icons.Outlined.FolderOpen
    val FolderShared: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.FolderShared else Icons.Outlined.FolderShared
    val FolderSpecial: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.FolderSpecial else Icons.Outlined.FolderSpecial
    val FolderZip: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.FolderZip else Icons.Outlined.FolderZip
    val FontDownload: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.FontDownload else Icons.Outlined.FontDownload
    val FormatListBulleted: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.FormatListBulleted else Icons.Outlined.FormatListBulleted
    val FormatQuote: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.FormatQuote else Icons.Outlined.FormatQuote
    val FormatSize: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.FormatSize else Icons.Outlined.FormatSize
    val Forum: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Forum else Icons.Outlined.Forum
    val Forward10: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Forward10 else Icons.Outlined.Forward10
    val Fullscreen: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Fullscreen else Icons.Outlined.Fullscreen
    val Gavel: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Gavel else Icons.Outlined.Gavel
    val GetApp: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.GetApp else Icons.Outlined.GetApp
    val GppGood: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.GppGood else Icons.Outlined.GppGood
    val GppMaybe: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.GppMaybe else Icons.Outlined.GppMaybe
    val GraphicEq: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.GraphicEq else Icons.Outlined.GraphicEq
    val GridView: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.GridView else Icons.Outlined.GridView
    val Handshake: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Handshake else Icons.Outlined.Handshake
    val Headphones: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Headphones else Icons.Outlined.Headphones
    val Help: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Help else Icons.Outlined.Help
    val HelpOutline: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.HelpOutline else Icons.Outlined.HelpOutline
    val HighQuality: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.HighQuality else Icons.Outlined.HighQuality
    val Highlight: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Highlight else Icons.Outlined.Highlight
    val History: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.History else Icons.Outlined.History
    val HistoryToggleOff: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.HistoryToggleOff else Icons.Outlined.HistoryToggleOff
    val Home: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Home else Icons.Outlined.Home
    val HourglassTop: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.HourglassTop else Icons.Outlined.HourglassTop
    val Http: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Http else Icons.Outlined.Http
    val Https: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Https else Icons.Outlined.Https
    val Image: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Image else Icons.Outlined.Image
    val Info: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Info else Icons.Outlined.Info
    val InstallMobile: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.InstallMobile else Icons.Outlined.InstallMobile
    val InvertColors: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.InvertColors else Icons.Outlined.InvertColors
    val Javascript: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Javascript else Icons.Outlined.Javascript
    val Key: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Key else Icons.Outlined.Key
    val KeyboardArrowDown: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.KeyboardArrowDown else Icons.Outlined.KeyboardArrowDown
    val KeyboardArrowUp: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.KeyboardArrowUp else Icons.Outlined.KeyboardArrowUp
    val Label: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Label else Icons.Outlined.Label
    val Language: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Language else Icons.Outlined.Language
    val LaptopMac: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.LaptopMac else Icons.Outlined.LaptopMac
    val Launch: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Launch else Icons.Outlined.Launch
    val Layers: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Layers else Icons.Outlined.Layers
    val LayersClear: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.LayersClear else Icons.Outlined.LayersClear
    val Lens: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Lens else Icons.Outlined.Lens
    val LightMode: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.LightMode else Icons.Outlined.LightMode
    val Lightbulb: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Lightbulb else Icons.Outlined.Lightbulb
    val Link: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Link else Icons.Outlined.Link
    val LinkOff: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.LinkOff else Icons.Outlined.LinkOff
    val LocalFlorist: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.LocalFlorist else Icons.Outlined.LocalFlorist
    val LocationOn: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.LocationOn else Icons.Outlined.LocationOn
    val Lock: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Lock else Icons.Outlined.Lock
    val LockOpen: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.LockOpen else Icons.Outlined.LockOpen
    val Mail: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Mail else Icons.Outlined.Mail
    val ManageAccounts: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.ManageAccounts else Icons.Outlined.ManageAccounts
    val ManageSearch: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.ManageSearch else Icons.Outlined.ManageSearch
    val Map: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Map else Icons.Outlined.Map
    val Memory: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Memory else Icons.Outlined.Memory
    val Menu: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Menu else Icons.Outlined.Menu
    val MenuBook: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.MenuBook else Icons.Outlined.MenuBook
    val MenuOpen: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.MenuOpen else Icons.Outlined.MenuOpen
    val Mic: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Mic else Icons.Outlined.Mic
    val MicOff: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.MicOff else Icons.Outlined.MicOff
    val MobileFriendly: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.MobileFriendly else Icons.Outlined.MobileFriendly
    val MoreHoriz: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.MoreHoriz else Icons.Outlined.MoreHoriz
    val MoreVert: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.MoreVert else Icons.Outlined.MoreVert
    val Movie: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Movie else Icons.Outlined.Movie
    val MovieFilter: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.MovieFilter else Icons.Outlined.MovieFilter
    val MusicNote: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.MusicNote else Icons.Outlined.MusicNote
    val MyLocation: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.MyLocation else Icons.Outlined.MyLocation
    val NetworkCheck: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.NetworkCheck else Icons.Outlined.NetworkCheck
    val Newspaper: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Newspaper else Icons.Outlined.Newspaper
    val Nightlight: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Nightlight else Icons.Outlined.Nightlight
    val NoEncryption: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.NoEncryption else Icons.Outlined.NoEncryption
    val NorthWest: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.NorthWest else Icons.Outlined.NorthWest
    val Notifications: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Notifications else Icons.Outlined.Notifications
    val NotificationsActive: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.NotificationsActive else Icons.Outlined.NotificationsActive
    val NotificationsOff: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.NotificationsOff else Icons.Outlined.NotificationsOff
    val OndemandVideo: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.OndemandVideo else Icons.Outlined.OndemandVideo
    val OpenInBrowser: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.OpenInBrowser else Icons.Outlined.OpenInBrowser
    val Palette: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Palette else Icons.Outlined.Palette
    val Password: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Password else Icons.Outlined.Password
    val Pause: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Pause else Icons.Outlined.Pause
    val PauseCircle: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.PauseCircle else Icons.Outlined.PauseCircle
    val PermDeviceInformation: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.PermDeviceInformation else Icons.Outlined.PermDeviceInformation
    val Person: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Person else Icons.Outlined.Person
    val PersonAdd: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.PersonAdd else Icons.Outlined.PersonAdd
    val PersonOutline: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.PersonOutline else Icons.Outlined.PersonOutline
    val Pets: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Pets else Icons.Outlined.Pets
    val Phone: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Phone else Icons.Outlined.Phone
    val PhoneAndroid: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.PhoneAndroid else Icons.Outlined.PhoneAndroid
    val PhoneIphone: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.PhoneIphone else Icons.Outlined.PhoneIphone
    val PhotoCamera: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.PhotoCamera else Icons.Outlined.PhotoCamera
    val PhotoLibrary: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.PhotoLibrary else Icons.Outlined.PhotoLibrary
    val PictureAsPdf: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.PictureAsPdf else Icons.Outlined.PictureAsPdf
    val PictureInPicture: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.PictureInPicture else Icons.Outlined.PictureInPicture
    val PictureInPictureAlt: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.PictureInPictureAlt else Icons.Outlined.PictureInPictureAlt
    val Place: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Place else Icons.Outlined.Place
    val PlayArrow: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.PlayArrow else Icons.Outlined.PlayArrow
    val PlayCircle: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.PlayCircle else Icons.Outlined.PlayCircle
    val Policy: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Policy else Icons.Outlined.Policy
    val PowerSettingsNew: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.PowerSettingsNew else Icons.Outlined.PowerSettingsNew
    val Preview: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Preview else Icons.Outlined.Preview
    val Print: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Print else Icons.Outlined.Print
    val PrivacyTip: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.PrivacyTip else Icons.Outlined.PrivacyTip
    val Psychology: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Psychology else Icons.Outlined.Psychology
    val Public: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Public else Icons.Outlined.Public
    val PushPin: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.PushPin else Icons.Outlined.PushPin
    val QrCode: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.QrCode else Icons.Outlined.QrCode
    val QrCode2: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.QrCode2 else Icons.Outlined.QrCode2
    val QrCodeScanner: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.QrCodeScanner else Icons.Outlined.QrCodeScanner
    val QuestionAnswer: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.QuestionAnswer else Icons.Outlined.QuestionAnswer
    val QueueMusic: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.QueueMusic else Icons.Outlined.QueueMusic
    val RadioButtonUnchecked: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.RadioButtonUnchecked else Icons.Outlined.RadioButtonUnchecked
    val Refresh: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Refresh else Icons.Outlined.Refresh
    val Remove: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Remove else Icons.Outlined.Remove
    val RemoveCircleOutline: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.RemoveCircleOutline else Icons.Outlined.RemoveCircleOutline
    val Repeat: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Repeat else Icons.Outlined.Repeat
    val RepeatOne: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.RepeatOne else Icons.Outlined.RepeatOne
    val Replay10: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Replay10 else Icons.Outlined.Replay10
    val RestartAlt: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.RestartAlt else Icons.Outlined.RestartAlt
    val Restore: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Restore else Icons.Outlined.Restore
    val RestoreFromTrash: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.RestoreFromTrash else Icons.Outlined.RestoreFromTrash
    val Reviews: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Reviews else Icons.Outlined.Reviews
    val RocketLaunch: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.RocketLaunch else Icons.Outlined.RocketLaunch
    val RotateRight: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.RotateRight else Icons.Outlined.RotateRight
    val Router: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Router else Icons.Outlined.Router
    val RssFeed: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.RssFeed else Icons.Outlined.RssFeed
    val Rule: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Rule else Icons.Outlined.Rule
    val Save: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Save else Icons.Outlined.Save
    val SaveAlt: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.SaveAlt else Icons.Outlined.SaveAlt
    val Schedule: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Schedule else Icons.Outlined.Schedule
    val School: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.School else Icons.Outlined.School
    val Science: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Science else Icons.Outlined.Science
    val ScreenRotation: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.ScreenRotation else Icons.Outlined.ScreenRotation
    val Screenshot: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Screenshot else Icons.Outlined.Screenshot
    val SdCard: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.SdCard else Icons.Outlined.SdCard
    val Search: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Search else Icons.Outlined.Search
    val SearchOff: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.SearchOff else Icons.Outlined.SearchOff
    val Security: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Security else Icons.Outlined.Security
    val SecurityUpdateGood: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.SecurityUpdateGood else Icons.Outlined.SecurityUpdateGood
    val SelectAll: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.SelectAll else Icons.Outlined.SelectAll
    val Send: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Send else Icons.Outlined.Send
    val Sensors: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Sensors else Icons.Outlined.Sensors
    val Settings: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Settings else Icons.Outlined.Settings
    val Share: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Share else Icons.Outlined.Share
    val Shield: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Shield else Icons.Outlined.Shield
    val ShieldMoon: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.ShieldMoon else Icons.Outlined.ShieldMoon
    val ShoppingBag: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.ShoppingBag else Icons.Outlined.ShoppingBag
    val ShoppingCart: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.ShoppingCart else Icons.Outlined.ShoppingCart
    val Shuffle: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Shuffle else Icons.Outlined.Shuffle
    val SkipNext: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.SkipNext else Icons.Outlined.SkipNext
    val SkipPrevious: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.SkipPrevious else Icons.Outlined.SkipPrevious
    val SmartDisplay: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.SmartDisplay else Icons.Outlined.SmartDisplay
    val SmartToy: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.SmartToy else Icons.Outlined.SmartToy
    val Sms: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Sms else Icons.Outlined.Sms
    val SortByAlpha: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.SortByAlpha else Icons.Outlined.SortByAlpha
    val Source: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Source else Icons.Outlined.Source
    val Spa: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Spa else Icons.Outlined.Spa
    val SpaceBar: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.SpaceBar else Icons.Outlined.SpaceBar
    val Speaker: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Speaker else Icons.Outlined.Speaker
    val Speed: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Speed else Icons.Outlined.Speed
    val Splitscreen: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Splitscreen else Icons.Outlined.Splitscreen
    val SportsEsports: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.SportsEsports else Icons.Outlined.SportsEsports
    val Star: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Star else Icons.Outlined.Star
    val StarBorder: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.StarBorder else Icons.Outlined.StarBorder
    val StarOutline: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.StarOutline else Icons.Outlined.StarOutline
    val Stars: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Stars else Icons.Outlined.Stars
    val Stop: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Stop else Icons.Outlined.Stop
    val Storage: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Storage else Icons.Outlined.Storage
    val Style: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Style else Icons.Outlined.Style
    val Subject: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Subject else Icons.Outlined.Subject
    val Subtitles: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Subtitles else Icons.Outlined.Subtitles
    val Summarize: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Summarize else Icons.Outlined.Summarize
    val SupportAgent: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.SupportAgent else Icons.Outlined.SupportAgent
    val SwapHoriz: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.SwapHoriz else Icons.Outlined.SwapHoriz
    val SwapVert: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.SwapVert else Icons.Outlined.SwapVert
    val Swipe: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Swipe else Icons.Outlined.Swipe
    val Sync: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Sync else Icons.Outlined.Sync
    val SystemUpdate: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.SystemUpdate else Icons.Outlined.SystemUpdate
    val SystemUpdateAlt: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.SystemUpdateAlt else Icons.Outlined.SystemUpdateAlt
    val Tab: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Tab else Icons.Outlined.Tab
    val TabUnselected: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.TabUnselected else Icons.Outlined.TabUnselected
    val TableRows: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.TableRows else Icons.Outlined.TableRows
    val TabletMac: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.TabletMac else Icons.Outlined.TabletMac
    val Terminal: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Terminal else Icons.Outlined.Terminal
    val TextFields: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.TextFields else Icons.Outlined.TextFields
    val TextFormat: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.TextFormat else Icons.Outlined.TextFormat
    val Timer: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Timer else Icons.Outlined.Timer
    val TouchApp: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.TouchApp else Icons.Outlined.TouchApp
    val Translate: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Translate else Icons.Outlined.Translate
    val TravelExplore: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.TravelExplore else Icons.Outlined.TravelExplore
    val Tune: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Tune else Icons.Outlined.Tune
    val Tv: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Tv else Icons.Outlined.Tv
    val UnfoldMore: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.UnfoldMore else Icons.Outlined.UnfoldMore
    val Update: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Update else Icons.Outlined.Update
    val Verified: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Verified else Icons.Outlined.Verified
    val VerifiedUser: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.VerifiedUser else Icons.Outlined.VerifiedUser
    val VerticalAlignBottom: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.VerticalAlignBottom else Icons.Outlined.VerticalAlignBottom
    val VerticalSplit: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.VerticalSplit else Icons.Outlined.VerticalSplit
    val Vibration: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Vibration else Icons.Outlined.Vibration
    val VideoFile: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.VideoFile else Icons.Outlined.VideoFile
    val VideoLibrary: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.VideoLibrary else Icons.Outlined.VideoLibrary
    val Videocam: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Videocam else Icons.Outlined.Videocam
    val ViewCarousel: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.ViewCarousel else Icons.Outlined.ViewCarousel
    val ViewDay: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.ViewDay else Icons.Outlined.ViewDay
    val ViewInAr: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.ViewInAr else Icons.Outlined.ViewInAr
    val ViewList: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.ViewList else Icons.Outlined.ViewList
    val Visibility: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Visibility else Icons.Outlined.Visibility
    val VisibilityOff: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.VisibilityOff else Icons.Outlined.VisibilityOff
    val VolunteerActivism: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.VolunteerActivism else Icons.Outlined.VolunteerActivism
    val VpnKey: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.VpnKey else Icons.Outlined.VpnKey
    val VpnLock: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.VpnLock else Icons.Outlined.VpnLock
    val Wallpaper: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Wallpaper else Icons.Outlined.Wallpaper
    val Warning: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Warning else Icons.Outlined.Warning
    val WarningAmber: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.WarningAmber else Icons.Outlined.WarningAmber
    val Water: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Water else Icons.Outlined.Water
    val WaterDrop: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.WaterDrop else Icons.Outlined.WaterDrop
    val Waves: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Waves else Icons.Outlined.Waves
    val WbSunny: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.WbSunny else Icons.Outlined.WbSunny
    val Web: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Web else Icons.Outlined.Web
    val Widgets: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Widgets else Icons.Outlined.Widgets
    val Wifi: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Wifi else Icons.Outlined.Wifi
    val WifiOff: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.WifiOff else Icons.Outlined.WifiOff
    val WifiProtectedSetup: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.WifiProtectedSetup else Icons.Outlined.WifiProtectedSetup
    val Work: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Work else Icons.Outlined.Work
    val Workspaces: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.Workspaces else Icons.Outlined.Workspaces
    val WrapText: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.WrapText else Icons.Outlined.WrapText
    val ZoomIn: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.ZoomIn else Icons.Outlined.ZoomIn
    val ZoomOutMap: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.Rounded.ZoomOutMap else Icons.Outlined.ZoomOutMap
    val ArrowBack: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.AutoMirrored.Rounded.ArrowBack else Icons.AutoMirrored.Outlined.ArrowBack
    val ArrowForward: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.AutoMirrored.Rounded.ArrowForward else Icons.AutoMirrored.Outlined.ArrowForward
    val InsertDriveFile: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.AutoMirrored.Rounded.InsertDriveFile else Icons.AutoMirrored.Outlined.InsertDriveFile
    val KeyboardArrowLeft: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.AutoMirrored.Rounded.KeyboardArrowLeft else Icons.AutoMirrored.Outlined.KeyboardArrowLeft
    val KeyboardArrowRight: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.AutoMirrored.Rounded.KeyboardArrowRight else Icons.AutoMirrored.Outlined.KeyboardArrowRight
    val OpenInNew: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.AutoMirrored.Rounded.OpenInNew else Icons.AutoMirrored.Outlined.OpenInNew
    val Sort: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.AutoMirrored.Rounded.Sort else Icons.AutoMirrored.Outlined.Sort
    val Undo: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.AutoMirrored.Rounded.Undo else Icons.AutoMirrored.Outlined.Undo
    val VolumeDown: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.AutoMirrored.Rounded.VolumeDown else Icons.AutoMirrored.Outlined.VolumeDown
    val VolumeMute: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.AutoMirrored.Rounded.VolumeMute else Icons.AutoMirrored.Outlined.VolumeMute
    val VolumeOff: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Outlined.VolumeOff
    val VolumeUp: ImageVector
        @Composable get() = if (LocalPetalIconStyleSolid.current) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Outlined.VolumeUp
}
