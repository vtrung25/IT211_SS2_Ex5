package com.example.b1_ss02_it211.service;

import com.example.b1_ss02_it211.entity.MagicFutureEvent;
import com.example.b1_ss02_it211.entity.MagicFutureEvent.EventStatus;
import com.example.b1_ss02_it211.entity.WishRecord;
import com.example.b1_ss02_it211.entity.WishRecord.WishStatus;
import com.example.b1_ss02_it211.entity.WishRecord.WishType;
import com.example.b1_ss02_it211.exception.FutureEventNotFoundException;
import com.example.b1_ss02_it211.exception.InvalidWishException;
import com.example.b1_ss02_it211.exception.WishLimitExceededException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class GenieService {

    private static final int MAX_WISHES = 3;

    private static final AtomicInteger wishCount = new AtomicInteger(0);
    private static final AtomicLong wishRecordIdCounter = new AtomicLong(1);
    private static final AtomicLong eventIdCounter = new AtomicLong(1);

    private static final List<WishRecord> wishHistory = new ArrayList<>();
    private static final List<MagicFutureEvent> futureEvents = new ArrayList<>();

    private static final List<String> ORACLE_PROPHECIES = Arrays.asList(
            "Năm 2027, bạn sẽ đứng trên đỉnh núi của sự nghiệp – hãy chuẩn bị từ hôm nay.",
            "Một người xa lạ sẽ thay đổi cuộc đời bạn trong vòng 100 ngày tới.",
            "Thần đèn thấy ánh sáng rực rỡ ở phía Đông – cơ hội lớn đang chờ bạn ở đó.",
            "Đừng sợ bóng tối. Mặt trời luôn mọc sau mỗi đêm dài – tương lai bạn tươi sáng.",
            "Một quyết định táo bạo trong năm tới sẽ mang lại thứ bạn đã ước mơ suốt bấy lâu.",
            "Thần đèn nhìn thấy bạn đang đứng trước ngã ba. Hãy chọn con đường tim mách bảo.",
            "Năm 2028 sẽ là năm vàng son của bạn – gieo hạt từ bây giờ để gặt hái sau này.",
            "Sự kiên nhẫn của bạn sắp được đền đáp. Thành công đang đến gần hơn bạn nghĩ.",
            "Thần đèn thấy một chuyến đi xa sẽ mở ra chân trời mới trong tương lai của bạn.",
            "Hãy tin vào trực giác. Tương lai thuộc về người dám ước và dám làm."
    );

    private static final List<String> VALID_CATEGORIES =
            Arrays.asList("CAREER", "TRAVEL", "WEALTH", "HEALTH", "LOVE", "EDUCATION", "FAMILY");

    public MagicFutureEvent summonFutureEvent(String title, String category, String targetYear) {
        validateSummonInput(title, category, targetYear);
        checkWishLimit("Triệu hồi sự kiện tương lai: " + title, WishType.SUMMON_EVENT);

        MagicFutureEvent event = new MagicFutureEvent(
                eventIdCounter.getAndIncrement(),
                title.trim(),
                category.trim().toUpperCase(),
                targetYear.trim(),
                EventStatus.PENDING
        );
        futureEvents.add(event);

        logWish(WishType.SUMMON_EVENT, WishStatus.GRANTED,
                "Thần đèn đã ghi nhận sự kiện tương lai của bạn!",
                "Tạo sự kiện: [" + category.toUpperCase() + "] " + title + " (năm " + targetYear + ")");

        return event;
    }

    public MagicFutureEvent activateFutureEvent(Long id) {
        MagicFutureEvent event = findEventById(id);

        if (event.getStatus() != EventStatus.PENDING) {
            throw new InvalidWishException(
                    "Sự kiện này đang ở trạng thái '" + event.getStatus() + "' và không thể kích hoạt. " +
                    "Chỉ sự kiện ở trạng thái PENDING mới có thể kích hoạt."
            );
        }

        checkWishLimit("Kích hoạt sự kiện ID=" + id, WishType.ACTIVATE_EVENT);
        event.setStatus(EventStatus.ACTIVATED);

        logWish(WishType.ACTIVATE_EVENT, WishStatus.GRANTED,
                "Thần đèn đã kích hoạt sự kiện tương lai của bạn! Hãy chuẩn bị đón nhận.",
                "Kích hoạt sự kiện ID=" + id + ": " + event.getTitle());

        return event;
    }

    public String askOracle() {
        checkWishLimit("Hỏi lời tiên tri", WishType.ASK_ORACLE);

        int index = (int) (Math.random() * ORACLE_PROPHECIES.size());
        String prophecy = ORACLE_PROPHECIES.get(index);

        logWish(WishType.ASK_ORACLE, WishStatus.GRANTED,
                prophecy,
                "Hỏi lời tiên tri về tương lai");

        return prophecy;
    }

    public List<WishRecord> getWishHistory() {
        return new ArrayList<>(wishHistory);
    }

    public int getRemainingWishes() {
        return Math.max(0, MAX_WISHES - wishCount.get());
    }

    public int getUsedWishes() {
        return wishCount.get();
    }

    public void reset() {
        wishCount.set(0);
        wishHistory.clear();
        futureEvents.clear();
        wishRecordIdCounter.set(1);
        eventIdCounter.set(1);
    }

    private void checkWishLimit(String requestDetail, WishType wishType) {
        if (wishCount.get() >= MAX_WISHES) {
            logWish(wishType, WishStatus.REJECTED,
                    "Thần đèn đã hết lượt ước! Bạn đã dùng hết 3 điều ước của mình.",
                    requestDetail);

            throw new WishLimitExceededException(
                    "Thần đèn đã hết lượt ước! Bạn đã sử dụng hết " + MAX_WISHES +
                    " điều ước. Không có điều ước nào được thực hiện thêm nữa."
            );
        }
        wishCount.incrementAndGet();
    }

    private void validateSummonInput(String title, String category, String targetYear) {
        if (title == null || title.isBlank()) {
            throw new InvalidWishException("Trường 'title' (tiêu đề sự kiện) không được để trống.");
        }
        if (category == null || category.isBlank()) {
            throw new InvalidWishException(
                    "Trường 'category' không được để trống. Các danh mục hợp lệ: " + VALID_CATEGORIES
            );
        }
        if (!VALID_CATEGORIES.contains(category.trim().toUpperCase())) {
            throw new InvalidWishException(
                    "Danh mục '" + category + "' không hợp lệ. Vui lòng chọn một trong: " + VALID_CATEGORIES
            );
        }
        if (targetYear == null || targetYear.isBlank()) {
            throw new InvalidWishException("Trường 'targetYear' (năm mục tiêu) không được để trống.");
        }
        try {
            int year = Integer.parseInt(targetYear.trim());
            if (year < 2025) {
                throw new InvalidWishException(
                        "Năm mục tiêu phải từ 2025 trở đi. Thần đèn không thể giúp bạn ước về quá khứ!"
                );
            }
        } catch (NumberFormatException e) {
            throw new InvalidWishException("Trường 'targetYear' phải là một số năm hợp lệ (ví dụ: 2030).");
        }
    }

    private MagicFutureEvent findEventById(Long id) {
        return futureEvents.stream()
                .filter(e -> e.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new FutureEventNotFoundException(id));
    }

    private void logWish(WishType wishType, WishStatus status, String message, String requestDetail) {
        WishRecord record = new WishRecord(
                wishRecordIdCounter.getAndIncrement(),
                wishType,
                status,
                message,
                requestDetail,
                LocalDateTime.now()
        );
        wishHistory.add(record);
    }
}
