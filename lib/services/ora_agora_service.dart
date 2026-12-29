import 'dart:async';
import 'dart:io';

import 'package:agora_rtc_engine/agora_rtc_engine.dart';
import 'package:flutter/foundation.dart';
import 'package:permission_handler/permission_handler.dart';

import 'ora_cloud_service.dart';

class OraAgoraService {
  RtcEngine? _engine;
  String? _initializedAppId;
  String? _currentChannel;
  int _localRtcUid = 0;

  bool isConnected = false;
  bool _speakerMuted = false;
  bool isMusicPlaying = false;
  bool isMusicPaused = false;
  String? currentSongTitle;
  String? currentSongPath;
  int musicPositionMs = 0;
  int musicDurationMs = 0;
  int musicVolume = 65;
  bool _suppressCompletion = false;
  Timer? _musicTickTimer;

  final Set<int> activeSpeakerUids = {};

  void Function()? onSpeakersChanged;
  void Function()? onMusicChanged;
  void Function()? onSongCompleted;

  static int numericUidFromString(String uid) {
    final parsed = int.tryParse(uid);
    if (parsed != null && parsed > 0 && parsed < 2147483647) {
      return parsed;
    }
    var h = 2166136261;
    for (final cu in uid.codeUnits) {
      h ^= cu;
      h = (h * 16777619) & 0x7FFFFFFF;
    }
    return h == 0 ? 1001 : h;
  }

  Future<bool> _ensureMicPermission() async {
    if (kIsWeb || (!Platform.isAndroid && !Platform.isIOS)) return false;
    try {
      final status = await Permission.microphone.status;
      if (status.isGranted) return true;
      final req = await Permission.microphone.request();
      return req.isGranted;
    } catch (_) {
      return false;
    }
  }

  Future<String?> joinRoom({
    required OraCloudService cloud,
    required String channelId,
    required String userUid,
    required bool asBroadcaster,
    required bool micMuted,
    required bool speakerMuted,
  }) async {
    if (kIsWeb || (!Platform.isAndroid && !Platform.isIOS)) return null;
    try {
      if (asBroadcaster) {
        final ok = await _ensureMicPermission();
        if (!ok) {
          return 'Voice room mein bolne ke liye Microphone permission chahiye.';
        }
      }
      _localRtcUid = numericUidFromString(userUid);
      _speakerMuted = speakerMuted;
      // Always request publisher token so guests can unmute & talk immediately upon taking any seat
      final bundle = await cloud.fetchAgoraToken(
        channel: channelId,
        uid: _localRtcUid,
        publisher: true,
      );
      if (bundle == null) {
        return 'Agora voice token server se nahi mila. Internet check karein.';
      }

      if (_engine == null || _initializedAppId != bundle.appId) {
        await _engine?.release();
        final eng = createAgoraRtcEngine();
        await eng.initialize(
          RtcEngineContext(
            appId: bundle.appId,
            channelProfile: ChannelProfileType.channelProfileLiveBroadcasting,
          ),
        );
        eng.registerEventHandler(
          RtcEngineEventHandler(
            onJoinChannelSuccess: (_, __) async {
              isConnected = true;
              try {
                await eng.setEnableSpeakerphone(true);
                await eng.muteAllRemoteAudioStreams(_speakerMuted);
              } catch (_) {}
              onMusicChanged?.call();
            },
            onUserJoined: (_, remoteUid, __) async {
              if (!_speakerMuted) {
                try {
                  await eng.muteRemoteAudioStream(uid: remoteUid, muted: false);
                } catch (_) {}
              }
            },
            onAudioVolumeIndication: (conn, speakers, count, total) {
              activeSpeakerUids.clear();
              for (final s in speakers) {
                if ((s.volume ?? 0) > 8 || s.vad == 1) {
                  final u = (s.uid ?? 0) == 0 ? _localRtcUid : s.uid!;
                  activeSpeakerUids.add(u);
                }
              }
              onSpeakersChanged?.call();
            },
            onAudioMixingStateChanged: (state, reason) {
              if (state == AudioMixingStateType.audioMixingStatePlaying) {
                _suppressCompletion = false;
                isMusicPlaying = true;
                isMusicPaused = false;
                _startMusicTick();
                _refreshSongDuration();
              } else if (state == AudioMixingStateType.audioMixingStatePaused) {
                isMusicPlaying = true;
                isMusicPaused = true;
                _stopMusicTick();
              } else if (state == AudioMixingStateType.audioMixingStateStopped ||
                  state == AudioMixingStateType.audioMixingStateFailed) {
                final shouldAdvance =
                    !_suppressCompletion &&
                    state == AudioMixingStateType.audioMixingStateStopped &&
                    currentSongPath != null;
                _suppressCompletion = false;
                isMusicPlaying = false;
                isMusicPaused = false;
                musicPositionMs = 0;
                _stopMusicTick();
                onMusicChanged?.call();
                if (shouldAdvance) {
                  onSongCompleted?.call();
                }
                return;
              }
              onMusicChanged?.call();
            },
            onAudioMixingPositionChanged: (pos) {
              musicPositionMs = pos;
              onMusicChanged?.call();
            },
          ),
        );
        await eng.enableAudio();
        await eng.setAudioProfile(
          profile: AudioProfileType.audioProfileDefault,
          scenario: AudioScenarioType.audioScenarioChatroom,
        );
        await eng.setDefaultAudioRouteToSpeakerphone(true);
        await eng.enableLocalAudio(true);
        await eng.adjustPlaybackSignalVolume(100);
        await eng.adjustRecordingSignalVolume(100);
        await eng.enableAudioVolumeIndication(
          interval: 350,
          smooth: 3,
          reportVad: true,
        );
        _engine = eng;
        _initializedAppId = bundle.appId;
      }

      if (_currentChannel != null && _currentChannel != channelId) {
        await _engine!.leaveChannel();
      }
      _currentChannel = channelId;

      await _engine!.setDefaultAudioRouteToSpeakerphone(true);
      await _engine!.setClientRole(
        role: asBroadcaster
            ? ClientRoleType.clientRoleBroadcaster
            : ClientRoleType.clientRoleAudience,
      );
      await _engine!.joinChannel(
        token: bundle.token,
        channelId: channelId,
        uid: _localRtcUid,
        options: ChannelMediaOptions(
          channelProfile: ChannelProfileType.channelProfileLiveBroadcasting,
          clientRoleType: asBroadcaster
              ? ClientRoleType.clientRoleBroadcaster
              : ClientRoleType.clientRoleAudience,
          publishMicrophoneTrack: asBroadcaster && !micMuted,
          autoSubscribeAudio: true,
        ),
      );
      await _engine!.enableLocalAudio(asBroadcaster && !micMuted);
      await _engine!.muteLocalAudioStream(!asBroadcaster || micMuted);
      await _engine!.muteAllRemoteAudioStreams(speakerMuted);
      await _engine!.setEnableSpeakerphone(true);
      isConnected = true;
      return null;
    } catch (e) {
      return 'Agora voice error: $e';
    }
  }

  Future<void> _refreshSongDuration() async {
    try {
      musicDurationMs = await _engine?.getAudioMixingDuration() ?? 0;
      onMusicChanged?.call();
    } catch (_) {}
  }

  Future<void> setBroadcasterRole({
    required bool asBroadcaster,
    required bool micMuted,
  }) async {
    if (_engine == null || !isConnected) return;
    try {
      if (asBroadcaster) {
        await _ensureMicPermission();
      }
      final role = asBroadcaster
          ? ClientRoleType.clientRoleBroadcaster
          : ClientRoleType.clientRoleAudience;
      await _engine!.setClientRole(role: role);
      await _engine!.enableLocalAudio(asBroadcaster && !micMuted);
      await _engine!.updateChannelMediaOptions(
        ChannelMediaOptions(
          channelProfile: ChannelProfileType.channelProfileLiveBroadcasting,
          clientRoleType: role,
          publishMicrophoneTrack: asBroadcaster && !micMuted,
          autoSubscribeAudio: true,
        ),
      );
      await _engine!.muteLocalAudioStream(!asBroadcaster || micMuted);
      await _engine!.muteAllRemoteAudioStreams(_speakerMuted);
      await _engine!.setEnableSpeakerphone(true);
    } catch (_) {}
  }

  Future<void> setMicMuted(bool muted, {required bool onSeat}) async {
    if (_engine == null || !isConnected) return;
    try {
      if (onSeat && !muted) {
        await _ensureMicPermission();
      }
      await _engine!.enableLocalAudio(onSeat && !muted);
      await _engine!.updateChannelMediaOptions(
        ChannelMediaOptions(
          publishMicrophoneTrack: onSeat && !muted,
          autoSubscribeAudio: true,
        ),
      );
      await _engine!.muteLocalAudioStream(!onSeat || muted);
    } catch (_) {}
  }

  Future<void> setSpeakerMuted(bool muted) async {
    _speakerMuted = muted;
    if (_engine == null || !isConnected) return;
    try {
      await _engine!.muteAllRemoteAudioStreams(muted);
      if (!muted) {
        await _engine!.setEnableSpeakerphone(true);
      }
    } catch (_) {}
  }

  Future<String?> playDeviceSong({
    required String filePath,
    required String title,
  }) async {
    if (_engine == null || !isConnected) {
      return 'Pehle voice room se connect ho jaayein.';
    }
    try {
      _suppressCompletion = isMusicPlaying;
      try {
        await _engine!.stopAudioMixing();
      } catch (_) {}
      currentSongTitle = title;
      currentSongPath = filePath;
      musicPositionMs = 0;
      isMusicPlaying = true;
      isMusicPaused = false;
      _suppressCompletion = false;
      await _engine!.startAudioMixing(
        filePath: filePath,
        loopback: false,
        cycle: 1,
      );
      await _engine!.adjustAudioMixingVolume(musicVolume);
      await _refreshSongDuration();
      _startMusicTick();
      onMusicChanged?.call();
      return null;
    } catch (e) {
      _suppressCompletion = false;
      return 'Song play nahi ho saka: $e';
    }
  }

  Future<void> togglePauseMusic() async {
    if (_engine == null || !isMusicPlaying) return;
    try {
      if (isMusicPaused) {
        await _engine!.resumeAudioMixing();
        isMusicPaused = false;
        _startMusicTick();
      } else {
        await _engine!.pauseAudioMixing();
        isMusicPaused = true;
        _stopMusicTick();
      }
      onMusicChanged?.call();
    } catch (_) {}
  }

  Future<void> stopMusic() async {
    _stopMusicTick();
    if (_engine == null) return;
    _suppressCompletion = true;
    try {
      await _engine!.stopAudioMixing();
    } catch (_) {}
    isMusicPlaying = false;
    isMusicPaused = false;
    musicPositionMs = 0;
    musicDurationMs = 0;
    currentSongTitle = null;
    currentSongPath = null;
    onMusicChanged?.call();
  }

  void _startMusicTick() {
    _stopMusicTick();
    _musicTickTimer = Timer.periodic(const Duration(milliseconds: 500), (_) async {
      if (_engine == null || !isMusicPlaying || isMusicPaused) return;
      try {
        final pos = await _engine!.getAudioMixingCurrentPosition();
        if (pos >= 0) {
          musicPositionMs = pos;
          onMusicChanged?.call();
        }
      } catch (_) {}
    });
  }

  void _stopMusicTick() {
    _musicTickTimer?.cancel();
    _musicTickTimer = null;
  }

  Future<void> seekMusic(int posMs) async {
    if (_engine == null || !isMusicPlaying) return;
    try {
      await _engine!.setAudioMixingPosition(posMs);
      musicPositionMs = posMs;
      onMusicChanged?.call();
    } catch (_) {}
  }

  Future<void> setMusicVolume(int vol) async {
    musicVolume = vol.clamp(0, 100);
    onMusicChanged?.call();
    if (_engine == null || !isMusicPlaying) return;
    try {
      await _engine!.adjustAudioMixingVolume(musicVolume);
    } catch (_) {}
  }

  Future<void> leaveRoom() async {
    isConnected = false;
    _currentChannel = null;
    activeSpeakerUids.clear();
    await stopMusic();
    try {
      await _engine?.leaveChannel();
    } catch (_) {}
  }

  Future<void> dispose() async {
    await leaveRoom();
    try {
      await _engine?.release();
    } catch (_) {}
    _engine = null;
  }
}
