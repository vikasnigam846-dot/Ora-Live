import React from 'react';
import {
  StyleSheet,
  Text,
  View,
  ScrollView,
  Image,
  TouchableOpacity,
  StatusBar,
  SafeAreaView,
} from 'react-native';
import { LinearGradient } from 'expo-linear-gradient';
import { FontAwesome5, Ionicons } from '@expo/vector-icons';

// Dummy Member Data for Top Family Members (9 Members)
const members = [
  { id: 1, name: 'BAD BOY', role: 'Leader', isLive: false, level: 'Crown', image: 'https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?w=150' },
  { id: 2, name: 'Alex_Live', role: 'Live', isLive: true, level: 'Lv.1', image: 'https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=150' },
  { id: 3, name: 'Sarah_Star', role: 'Member', isLive: false, level: 'Lv.2', image: 'https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150' },
  { id: 4, name: 'Rider_01', role: 'Member', isLive: false, level: 'Lv.1', image: 'https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150' },
  { id: 5, name: 'Queen_B', role: 'Lv.1', isLive: false, level: 'Lv.1', image: 'https://images.unsplash.com/photo-1524504388940-b1c1722653e1?w=150' },
  { id: 6, name: 'Queen_B', role: 'Member', isLive: false, level: 'Lv.2', image: 'https://images.unsplash.com/photo-1438761681033-6461ffad8d80?w=150' },
  { id: 7, name: 'Zayn_Live', role: 'Live', isLive: true, level: 'Lv.1', image: 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150' },
  { id: 8, name: 'Aria_07', role: 'Member', isLive: false, level: 'Lv.1', image: 'https://images.unsplash.com/photo-1517841905240-472988babdf9?w=150' },
  { id: 9, name: 'King_OP', role: 'Member', isLive: false, level: 'Lv.1', image: 'https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?w=150' },
];

export default function FamilyProfileScreen() {
  return (
    <SafeAreaView style={styles.container}>
      <StatusBar barStyle="light-content" />
      <LinearGradient
        colors={['#05231c', '#041f19', '#02120e']}
        style={StyleSheet.absoluteFillObject}
      />

      <ScrollView showsVerticalScrollIndicator={false} contentContainerStyle={styles.scrollContent}>
        
        {/* Header Status Bar Items */}
        <View style={styles.topBar}>
          <Text style={styles.timeText}>9:51</Text>
          <View style={styles.rightIcons}>
            <Ionicons name="call-outline" size={14} color="#fff" style={styles.iconSpaced} />
            <Text style={styles.networkText}>39.5 KB/s</Text>
            <Ionicons name="wifi" size={14} color="#fff" style={styles.iconSpaced} />
            <Ionicons name="battery-full" size={16} color="#fff" />
          </View>
        </View>

        {/* Main Crown Avatar Section */}
        <View style={styles.headerSection}>
          <View style={styles.crownFrameContainer}>
            <View style={styles.wingsContainer}>
              {/* Left Wing Icon / Image */}
              <FontAwesome5 name="feather" size={24} color="#90e0c0" style={styles.wingLeft} />
              {/* Profile Image with Golden/Emerald Hexagon/Crown Ring */}
              <View style={styles.mainAvatarWrapper}>
                <Image
                  source={{ uri: 'https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?w=300' }}
                  style={styles.mainAvatar}
                />
                <View style={styles.crownBadge}>
                  <FontAwesome5 name="crown" size={12} color="#ffe066" />
                </View>
              </View>
              {/* Right Wing */}
              <FontAwesome5 name="feather" size={24} color="#90e0c0" style={styles.wingRight} />
            </View>
          </View>

          <Text style={styles.titleText}>💀 I A M  T H E  B A D  B O Y 💀</Text>
          <Text style={styles.idText}>ID: 10001</Text>
        </View>

        {/* Family EXP Card */}
        <LinearGradient
          colors={['rgba(15, 60, 48, 0.8)', 'rgba(8, 35, 28, 0.9)']}
          style={styles.expCard}
          start={{ x: 0, y: 0 }}
          end={{ x: 1, y: 1 }}
        >
          <View style={styles.expHeader}>
            <View style={styles.badgeContainer}>
              <View style={styles.levelCircle}><Text style={styles.levelCircleText}>Lv.1</Text></View>
              <Text style={styles.expTitle}>Family EXP</Text>
            </View>
            <View style={styles.rankingContainer}>
              <Text style={styles.rankingText}>Ranking of the Month {'>'}</Text>
              <View style={styles.rankingBadge}><Text style={styles.rankingNum}>1</Text></View>
            </View>
          </View>

          {/* Progress Bar */}
          <View style={styles.progressBarWrapper}>
            <View style={styles.expBadge}><Text style={styles.expLabel}>EXP</Text></View>
            <View style={styles.barBackground}>
              <LinearGradient
                colors={['#10b981', '#fbbf24']}
                start={{ x: 0, y: 0 }}
                end={{ x: 1, y: 0 }}
                style={[styles.barFill, { width: '60%' }]}
              />
              <Text style={styles.barText}>60000 / 100000</Text>
            </View>
            <Text style={styles.levelTarget}>Lv.2</Text>
          </View>

          <View style={styles.expFooter}>
            <Text style={styles.contributionText}>Experience I contributed: 60000 📜</Text>
            <Text style={styles.subLogo}>💀 I A M  T H E  B A D  B O Y 💀</Text>
          </View>
        </LinearGradient>

        {/* Tabs */}
        <View style={styles.tabContainer}>
          <TouchableOpacity style={[styles.tabButton, styles.activeTab]}>
            <Text style={styles.tabTextActive}>Home</Text>
          </TouchableOpacity>
          <TouchableOpacity style={styles.tabButton}>
            <Text style={styles.tabText}>Task</Text>
          </TouchableOpacity>
          <TouchableOpacity style={styles.tabButton}>
            <Text style={styles.tabText}>Trends</Text>
          </TouchableOpacity>
          <TouchableOpacity style={styles.tabButton}>
            <Text style={styles.tabText}>Gallery</Text>
          </TouchableOpacity>
        </View>

        {/* Family Announcement */}
        <View style={styles.announcementCard}>
          <Text style={styles.sectionHeading}>Family announcement</Text>
          <View style={styles.announcementRow}>
            <Text style={styles.announcementContent}>Ora Live official</Text>
            <Text style={styles.viewLink}>View {'>'}</Text>
          </View>
        </View>

        {/* Top Members of the Family */}
        <View style={styles.starSection}>
          <View style={styles.sectionHeaderRow}>
            <Text style={styles.sectionHeading}>Top Members of the Family</Text>
            <Ionicons name="chevron-forward" size={16} color="#90e0c0" />
          </View>

          <View style={styles.starCardsRow}>
            {/* Charm Star */}
            <View style={styles.starCard}>
              <View style={styles.starCircleOffline}>
                <Text style={styles.offlineText}>Offline</Text>
              </View>
              <Text style={styles.starTitle}>Charm Star</Text>
              <Text style={styles.starSub}>No data</Text>
            </View>

            {/* Wealth Star */}
            <View style={styles.starCard}>
              <View style={styles.starCircleOffline}>
                <Text style={styles.offlineText}>Offline</Text>
              </View>
              <Text style={styles.starTitle}>Wealth Star</Text>
              <Text style={styles.starSub}>No data</Text>
            </View>

            {/* Active Star */}
            <LinearGradient
              colors={['rgba(16, 185, 129, 0.2)', 'rgba(4, 30, 24, 0.8)']}
              style={[styles.starCard, styles.activeStarCard]}
            >
              <View style={styles.starCircleActive}>
                <Image
                  source={{ uri: 'https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?w=150' }}
                  style={styles.starAvatar}
                />
                <View style={styles.liveBadge}>
                  <Text style={styles.liveText}>● Live</Text>
                </View>
              </View>
              <Text style={styles.starTitleActive}>Active Star</Text>
              <Text style={styles.starSubLogo}>💀 I A M  B A D  B O Y 💀</Text>
            </LinearGradient>
          </View>
        </View>

        {/* Top Family Members Grid (9 Members) */}
        <View style={styles.membersSection}>
          <View style={styles.sectionHeaderRow}>
            <View style={styles.row}>
              <FontAwesome5 name="crown" size={14} color="#fbbf24" style={{ marginRight: 6 }} />
              <Text style={styles.sectionHeading}>Top Family Members (9/140)</Text>
            </View>
            <Text style={styles.memberCountLink}>1/140 {'>'}</Text>
          </View>

          <View style={styles.membersGrid}>
            {members.map((item) => (
              <View key={item.id} style={styles.memberItem}>
                <View style={styles.memberAvatarContainer}>
                  <Image source={{ uri: item.image }} style={styles.memberAvatar} />
                  {item.isLive && (
                    <View style={styles.memberLiveBadge}>
                      <Text style={styles.memberLiveText}>● Live</Text>
                    </View>
                  )}
                  <View style={styles.memberLevelBadge}>
                    <Text style={styles.memberLevelText}>{item.level}</Text>
                  </View>
                </View>
                <Text numberOfLines={1} style={styles.memberName}>{item.name}</Text>
              </View>
            ))}
          </View>
        </View>

      </ScrollView>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#02120e' },
  scrollContent: { paddingHorizontal: 16, paddingBottom: 40 },
  topBar: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    paddingVertical: 10,
  },
  timeText: { color: '#fff', fontSize: 13, fontWeight: '600' },
  rightIcons: { flexDirection: 'row', alignItems: 'center' },
  iconSpaced: { marginRight: 6 },
  networkText: { color: '#fff', fontSize: 10, marginRight: 6 },

  headerSection: { alignItems: 'center', marginTop: 10, marginBottom: 15 },
  crownFrameContainer: { alignItems: 'center', position: 'relative' },
  wingsContainer: { flexDirection: 'row', alignItems: 'center' },
  wingLeft: { marginRight: -10, transform: [{ rotate: '-15deg' }] },
  wingRight: { marginLeft: -10, transform: [{ rotate: '15deg' }] },
  mainAvatarWrapper: {
    width: 86,
    height: 86,
    borderRadius: 43,
    borderWidth: 3,
    borderColor: '#90e0c0',
    padding: 3,
    backgroundColor: '#05231c',
  },
  mainAvatar: { width: '100%', height: '100%', borderRadius: 40 },
  crownBadge: {
    position: 'absolute',
    top: -12,
    alignSelf: 'center',
    backgroundColor: '#05231c',
    padding: 3,
    borderRadius: 10,
    borderWidth: 1.5,
    borderColor: '#ffe066',
  },
  titleText: { color: '#fbbf24', fontSize: 15, fontWeight: '700', marginTop: 8 },
  idText: { color: '#90e0c0', fontSize: 11, marginTop: 2, opacity: 0.8 },

  expCard: {
    borderRadius: 16,
    padding: 14,
    borderWidth: 1.5,
    borderColor: '#10b981',
    marginBottom: 16,
  },
  expHeader: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' },
  badgeContainer: { flexDirection: 'row', alignItems: 'center' },
  levelCircle: {
    backgroundColor: '#02120e',
    borderRadius: 12,
    borderWidth: 1,
    borderColor: '#10b981',
    paddingHorizontal: 6,
    paddingVertical: 2,
    marginRight: 6,
  },
  levelCircleText: { color: '#10b981', fontSize: 10, fontWeight: '700' },
  expTitle: { color: '#fff', fontSize: 13, fontWeight: '600' },
  rankingContainer: { flexDirection: 'row', alignItems: 'center' },
  rankingText: { color: '#90e0c0', fontSize: 10, marginRight: 4 },
  rankingBadge: {
    backgroundColor: '#05231c',
    borderRadius: 6,
    borderWidth: 1,
    borderColor: '#fbbf24',
    width: 18,
    height: 18,
    alignItems: 'center',
    justifyContent: 'center',
  },
  rankingNum: { color: '#fbbf24', fontSize: 10, fontWeight: '700' },

  progressBarWrapper: { flexDirection: 'row', alignItems: 'center', marginTop: 12 },
  expBadge: {
    backgroundColor: '#fbbf24',
    paddingHorizontal: 4,
    paddingVertical: 2,
    borderRadius: 4,
    marginRight: 6,
  },
  expLabel: { color: '#02120e', fontSize: 9, fontWeight: '800' },
  barBackground: {
    flex: 1,
    height: 14,
    backgroundColor: 'rgba(2, 18, 14, 0.7)',
    borderRadius: 7,
    overflow: 'hidden',
    position: 'relative',
    justifyContent: 'center',
  },
  barFill: { height: '100%', borderRadius: 7 },
  barText: {
    position: 'absolute',
    alignSelf: 'center',
    color: '#fff',
    fontSize: 9,
    fontWeight: '700',
  },
  levelTarget: { color: '#fbbf24', fontSize: 11, fontWeight: '600', marginLeft: 6 },

  expFooter: { marginTop: 10, alignItems: 'center' },
  contributionText: { color: '#fff', fontSize: 10 },
  subLogo: { color: '#90e0c0', fontSize: 8, marginTop: 4, opacity: 0.6 },

  tabContainer: { flexDirection: 'row', justifyContent: 'space-between', marginBottom: 16 },
  tabButton: {
    flex: 1,
    paddingVertical: 10,
    alignItems: 'center',
    borderRadius: 20,
    marginHorizontal: 3,
    backgroundColor: 'rgba(15, 60, 48, 0.3)',
  },
  activeTab: { backgroundColor: '#10b981' },
  tabTextActive: { color: '#02120e', fontSize: 12, fontWeight: '700' },
  tabText: { color: '#90e0c0', fontSize: 12 },

  announcementCard: {
    backgroundColor: 'rgba(15, 60, 48, 0.4)',
    borderRadius: 12,
    padding: 12,
    marginBottom: 16,
  },
  sectionHeading: { color: '#90e0c0', fontSize: 12, fontWeight: '600', marginBottom: 6 },
  announcementRow: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' },
  announcementContent: { color: '#fff', fontSize: 12 },
  viewLink: { color: '#fbbf24', fontSize: 12 },

  starSection: { marginBottom: 16 },
  sectionHeaderRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: 10,
  },
  row: { flexDirection: 'row', alignItems: 'center' },
  starCardsRow: { flexDirection: 'row', justifyContent: 'space-between' },
  starCard: {
    flex: 1,
    backgroundColor: 'rgba(15, 60, 48, 0.3)',
    borderRadius: 12,
    borderWidth: 1,
    borderColor: '#10b981',
    padding: 10,
    alignItems: 'center',
    marginHorizontal: 4,
  },
  activeStarCard: { borderColor: '#fbbf24' },
  starCircleOffline: {
    width: 48,
    height: 48,
    borderRadius: 24,
    borderWidth: 2,
    borderColor: '#90e0c0',
    alignItems: 'center',
    justifyContent: 'center',
    marginBottom: 6,
  },
  offlineText: { color: '#90e0c0', fontSize: 9 },
  starCircleActive: {
    width: 48,
    height: 48,
    borderRadius: 24,
    borderWidth: 2,
    borderColor: '#fbbf24',
    position: 'relative',
    marginBottom: 6,
  },
  starAvatar: { width: '100%', height: '100%', borderRadius: 22 },
  liveBadge: {
    position: 'absolute',
    bottom: -4,
    backgroundColor: '#10b981',
    borderRadius: 6,
    paddingHorizontal: 4,
    paddingVertical: 1,
    alignSelf: 'center',
  },
  liveText: { color: '#fff', fontSize: 7, fontWeight: '700' },
  starTitle: { color: '#fff', fontSize: 10, fontWeight: '600' },
  starTitleActive: { color: '#fbbf24', fontSize: 10, fontWeight: '600' },
  starSub: { color: '#90e0c0', fontSize: 8, marginTop: 2 },
  starSubLogo: { color: '#fbbf24', fontSize: 7, marginTop: 2 },

  membersSection: { marginBottom: 20 },
  memberCountLink: { color: '#90e0c0', fontSize: 11 },
  membersGrid: { flexDirection: 'row', flexWrap: 'wrap', justifyContent: 'space-between' },
  memberItem: { width: '23%', alignItems: 'center', marginBottom: 14 },
  memberAvatarContainer: {
    width: 54,
    height: 54,
    borderRadius: 27,
    borderWidth: 2,
    borderColor: '#10b981',
    padding: 2,
    position: 'relative',
    marginBottom: 4,
  },
  memberAvatar: { width: '100%', height: '100%', borderRadius: 25 },
  memberLiveBadge: {
    position: 'absolute',
    bottom: -3,
    alignSelf: 'center',
    backgroundColor: '#ef4444',
    borderRadius: 6,
    paddingHorizontal: 4,
    paddingVertical: 1,
  },
  memberLiveText: { color: '#fff', fontSize: 6, fontWeight: '700' },
  memberLevelBadge: {
    position: 'absolute',
    top: -4,
    right: -4,
    backgroundColor: '#fbbf24',
    borderRadius: 6,
    paddingHorizontal: 3,
    paddingVertical: 1,
  },
  memberLevelText: { color: '#02120e', fontSize: 6, fontWeight: '800' },
  memberName: { color: '#fff', fontSize: 9, textAlign: 'center' },
});