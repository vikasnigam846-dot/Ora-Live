import 'package:flutter/material.dart';

import '../state/ora_store.dart';
import '../theme/ora_theme.dart';
import '../widgets/avatar_with_frame.dart';

class MessagesScreen extends StatefulWidget {
  final OraStore store;

  const MessagesScreen({super.key, required this.store});

  @override
  State<MessagesScreen> createState() => _MessagesScreenState();
}

class _MessagesScreenState extends State<MessagesScreen> {
  final _searchCtrl = TextEditingController();
  final _dmCtrl = TextEditingController();

  @override
  void dispose() {
    _searchCtrl.dispose();
    _dmCtrl.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final store = widget.store;
    final pal = OraPalette(store.isDark);

    if (store.activeDmPeer != null) {
      final chat = store.chats.firstWhere(
        (c) => c.peerName == store.activeDmPeer,
        orElse: () => store.chats.first,
      );
      return Scaffold(
        backgroundColor: pal.bg,
        body: SafeArea(
          child: Column(
            children: [
              Container(
                padding: const EdgeInsets.fromLTRB(10, 8, 14, 10),
                decoration: BoxDecoration(
                  color: pal.card,
                  border: Border(bottom: BorderSide(color: pal.border)),
                ),
                child: Row(
                  children: [
                    IconButton(
                      onPressed: store.closeDirectChat,
                      icon: Icon(
                        Icons.arrow_back_ios_new_rounded,
                        color: pal.ink,
                        size: 20,
                      ),
                    ),
                    AvatarWithFrame(name: chat.peerName, size: 38),
                    const SizedBox(width: 10),
                    Expanded(
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Text(
                            chat.peerName,
                            style: TextStyle(
                              color: pal.ink,
                              fontWeight: FontWeight.w800,
                              fontSize: 15.5,
                            ),
                          ),
                          Text(
                            chat.isOnline ? 'Online' : 'Offline',
                            style: TextStyle(
                              color: chat.isOnline ? OraColors.gold : pal.muted,
                              fontSize: 11.5,
                              fontWeight: FontWeight.w700,
                            ),
                          ),
                        ],
                      ),
                    ),
                  ],
                ),
              ),
              Expanded(
                child: ListView.builder(
                  padding: const EdgeInsets.all(14),
                  itemCount: chat.messages.length,
                  itemBuilder: (_, i) {
                    final m = chat.messages[i];
                    final mine = m.from == store.user.name;
                    return Align(
                      alignment:
                          mine ? Alignment.centerRight : Alignment.centerLeft,
                      child: Container(
                        margin: const EdgeInsets.only(bottom: 10),
                        padding: const EdgeInsets.symmetric(
                          horizontal: 14,
                          vertical: 10,
                        ),
                        constraints: BoxConstraints(
                          maxWidth: MediaQuery.of(context).size.width * 0.74,
                        ),
                        decoration: BoxDecoration(
                          gradient: mine ? OraColors.brandGrad : null,
                          color: mine ? null : pal.card,
                          borderRadius: BorderRadius.circular(18),
                          border: mine ? null : Border.all(color: pal.border),
                        ),
                        child: Text(
                          m.text,
                          style: TextStyle(
                            color: mine ? Colors.white : pal.ink,
                            fontSize: 14,
                            fontWeight: FontWeight.w500,
                          ),
                        ),
                      ),
                    );
                  },
                ),
              ),
              Container(
                padding: const EdgeInsets.fromLTRB(12, 8, 12, 14),
                decoration: BoxDecoration(
                  color: pal.card,
                  border: Border(top: BorderSide(color: pal.border)),
                ),
                child: Row(
                  children: [
                    Expanded(
                      child: TextField(
                        controller: _dmCtrl,
                        style: TextStyle(color: pal.ink),
                        decoration: InputDecoration(
                          hintText: 'Message likhein...',
                          hintStyle: TextStyle(color: pal.muted),
                          filled: true,
                          fillColor: pal.cardAlt,
                          border: OutlineInputBorder(
                            borderRadius: BorderRadius.circular(99),
                            borderSide: BorderSide(color: pal.border),
                          ),
                          contentPadding: const EdgeInsets.symmetric(
                            horizontal: 16,
                            vertical: 10,
                          ),
                        ),
                      ),
                    ),
                    const SizedBox(width: 8),
                    GestureDetector(
                      onTap: () {
                        if (_dmCtrl.text.trim().isEmpty) return;
                        store.sendDirectMessage(chat.peerName, _dmCtrl.text);
                        _dmCtrl.clear();
                      },
                      child: Container(
                        width: 44,
                        height: 44,
                        decoration: const BoxDecoration(
                          shape: BoxShape.circle,
                          gradient: OraColors.brandGrad,
                        ),
                        child: const Icon(
                          Icons.send_rounded,
                          color: Colors.white,
                          size: 20,
                        ),
                      ),
                    ),
                  ],
                ),
              ),
            ],
          ),
        ),
      );
    }

    final q = store.messageQuery.toLowerCase();
    final list = store.chats.where((c) {
      final onlineOk = store.messageFilter == 'All' || c.isOnline;
      final qOk = q.isEmpty || c.peerName.toLowerCase().contains(q);
      return onlineOk && qOk;
    }).toList();

    return Scaffold(
      backgroundColor: pal.bg,
      body: SafeArea(
        child: Column(
          children: [
            Padding(
              padding: const EdgeInsets.fromLTRB(16, 14, 16, 10),
              child: Row(
                children: [
                  Text(
                    'Messages',
                    style: TextStyle(
                      color: pal.ink,
                      fontSize: 22,
                      fontWeight: FontWeight.w900,
                    ),
                  ),
                  const Spacer(),
                  Container(
                    padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 5),
                    decoration: BoxDecoration(
                      color: pal.pill,
                      borderRadius: BorderRadius.circular(99),
                    ),
                    child: Text(
                      '${store.chats.length} chats',
                      style: TextStyle(
                        color: pal.accent,
                        fontSize: 12,
                        fontWeight: FontWeight.w800,
                      ),
                    ),
                  ),
                ],
              ),
            ),
            Padding(
              padding: const EdgeInsets.symmetric(horizontal: 14),
              child: Column(
                children: [
                  Container(
                    height: 42,
                    decoration: BoxDecoration(
                      color: pal.card,
                      borderRadius: BorderRadius.circular(99),
                      border: Border.all(color: pal.borderStrong),
                    ),
                    child: TextField(
                      controller: _searchCtrl,
                      onChanged: (v) => setState(() => store.messageQuery = v),
                      style: TextStyle(color: pal.ink, fontSize: 14),
                      decoration: InputDecoration(
                        prefixIcon: Icon(
                          Icons.search_rounded,
                          color: pal.accent,
                          size: 20,
                        ),
                        hintText: 'User search karein',
                        hintStyle: TextStyle(color: pal.muted, fontSize: 13.5),
                        border: InputBorder.none,
                        contentPadding: const EdgeInsets.symmetric(vertical: 10),
                      ),
                    ),
                  ),
                  const SizedBox(height: 10),
                  Row(
                    children: ['All', 'Online'].map((f) {
                      final sel = store.messageFilter == f;
                      return Padding(
                        padding: const EdgeInsets.only(right: 8),
                        child: GestureDetector(
                          onTap: () => setState(() => store.messageFilter = f),
                          child: Container(
                            padding: const EdgeInsets.symmetric(
                              horizontal: 16,
                              vertical: 7,
                            ),
                            decoration: BoxDecoration(
                              gradient: sel ? OraColors.brandGrad : null,
                              color: sel ? null : pal.card,
                              borderRadius: BorderRadius.circular(99),
                              border: sel ? null : Border.all(color: pal.border),
                            ),
                            child: Text(
                              f == 'All' ? 'Sab' : 'Online',
                              style: TextStyle(
                                color: sel ? Colors.white : pal.muted,
                                fontWeight: FontWeight.w800,
                                fontSize: 12.5,
                              ),
                            ),
                          ),
                        ),
                      );
                    }).toList(),
                  ),
                ],
              ),
            ),
            const SizedBox(height: 10),
            Expanded(
              child: list.isEmpty && store.directoryUsers.isEmpty
                  ? Center(
                      child: Text(
                        'Abhi koi conversation nahi hai.',
                        style: TextStyle(color: pal.muted),
                      ),
                    )
                  : ListView(
                      padding: const EdgeInsets.fromLTRB(14, 0, 14, 90),
                      children: [
                        ...list.map((chat) {
                          final last = chat.messages.isNotEmpty
                              ? chat.messages.last.text
                              : 'Nayi baat shuru karein';
                          return Padding(
                            padding: const EdgeInsets.only(bottom: 10),
                            child: GestureDetector(
                              onTap: () => store.openDirectChat(
                                chat.peerName,
                                peerUid: chat.peerUid,
                                peerPhotoUrl: chat.peerPhotoUrl,
                              ),
                              child: Container(
                                padding: const EdgeInsets.all(12),
                                decoration: BoxDecoration(
                                  color: pal.card,
                                  borderRadius: BorderRadius.circular(18),
                                  border: Border.all(color: pal.border),
                                ),
                                child: Row(
                                  children: [
                                    AvatarWithFrame(
                                      name: chat.peerName,
                                      photoUrl: chat.peerPhotoUrl,
                                      size: 46,
                                    ),
                                    const SizedBox(width: 12),
                                    Expanded(
                                      child: Column(
                                        crossAxisAlignment:
                                            CrossAxisAlignment.start,
                                        children: [
                                          Row(
                                            children: [
                                              Expanded(
                                                child: Text(
                                                  chat.peerName,
                                                  style: TextStyle(
                                                    color: pal.ink,
                                                    fontWeight: FontWeight.w800,
                                                    fontSize: 15,
                                                  ),
                                                ),
                                              ),
                                              Container(
                                                padding:
                                                    const EdgeInsets.symmetric(
                                                  horizontal: 8,
                                                  vertical: 2,
                                                ),
                                                decoration: BoxDecoration(
                                                  color: chat.isOnline
                                                      ? ac(OraColors.gold, 0.16)
                                                      : pal.cardAlt,
                                                  borderRadius:
                                                      BorderRadius.circular(99),
                                                ),
                                                child: Text(
                                                  chat.isOnline
                                                      ? 'Online'
                                                      : 'Offline',
                                                  style: TextStyle(
                                                    color: chat.isOnline
                                                        ? OraColors.gold
                                                        : pal.muted,
                                                    fontSize: 10.5,
                                                    fontWeight: FontWeight.w800,
                                                  ),
                                                ),
                                              ),
                                            ],
                                          ),
                                          const SizedBox(height: 4),
                                          Text(
                                            last,
                                            maxLines: 1,
                                            overflow: TextOverflow.ellipsis,
                                            style: TextStyle(
                                              color: pal.muted,
                                              fontSize: 12.5,
                                            ),
                                          ),
                                        ],
                                      ),
                                    ),
                                    const SizedBox(width: 6),
                                    Icon(
                                      Icons.chevron_right_rounded,
                                      color: pal.muted,
                                    ),
                                  ],
                                ),
                              ),
                            ),
                          );
                        }),
                        if (store.directoryUsers.isNotEmpty) ...[
                          Padding(
                            padding: const EdgeInsets.symmetric(vertical: 8),
                            child: Text(
                              'Registered Ora Users',
                              style: TextStyle(
                                color: pal.accent,
                                fontWeight: FontWeight.w800,
                                fontSize: 12.5,
                              ),
                            ),
                          ),
                          ...store.directoryUsers
                              .where((u) =>
                                  store.messageQuery.trim().isEmpty ||
                                  u.name.toLowerCase().contains(
                                      store.messageQuery.trim().toLowerCase()) ||
                                  u.uid.contains(store.messageQuery.trim()))
                              .map(
                                (u) => Padding(
                                  padding: const EdgeInsets.only(bottom: 8),
                                  child: ListTile(
                                    onTap: () => store.openDirectChat(
                                      u.name,
                                      peerUid: u.uid,
                                      peerPhotoUrl: u.photoUrl,
                                    ),
                                    shape: RoundedRectangleBorder(
                                      borderRadius: BorderRadius.circular(18),
                                      side: BorderSide(color: pal.border),
                                    ),
                                    tileColor: pal.card,
                                    leading: AvatarWithFrame(
                                      name: u.name,
                                      photoUrl: u.photoUrl,
                                      frameUrl: u.activeFrameUrl,
                                      size: 42,
                                    ),
                                    title: Text(
                                      u.name,
                                      style: TextStyle(
                                        color: pal.ink,
                                        fontWeight: FontWeight.w800,
                                      ),
                                    ),
                                    subtitle: Text(
                                      'UID: ${u.uid}',
                                      style: TextStyle(
                                        color: pal.muted,
                                        fontSize: 12,
                                      ),
                                    ),
                                    trailing: Icon(
                                      Icons.chat_rounded,
                                      color: pal.accent,
                                      size: 20,
                                    ),
                                  ),
                                ),
                              ),
                        ],
                      ],
                    ),
            ),
          ],
        ),
      ),
    );
  }
}
