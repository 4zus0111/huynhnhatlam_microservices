import { isApiError } from "@/lib/api-error"

/** All end-user text is Vietnamese and lives here (no i18n library). */
export const messages = {
  appName: "Quản lý nhà trọ",
  common: {
    loading: "Đang tải...",
    retry: "Thử lại",
    cancel: "Hủy",
    confirm: "Xác nhận",
    save: "Lưu",
    delete: "Xóa",
    logout: "Đăng xuất",
    empty: "Chưa có dữ liệu",
    loadError: "Không thể tải dữ liệu",
  },
  nav: {
    dashboard: "Tổng quan",
    properties: "Nhà trọ",
    rooms: "Phòng",
    tenants: "Khách thuê",
    contracts: "Hợp đồng",
    meterReadings: "Chỉ số điện nước",
    invoices: "Hóa đơn",
    incidents: "Sự cố",
    reports: "Báo cáo",
    notifications: "Thông báo",
    settings: "Cài đặt",
    home: "Trang chủ",
    profile: "Cá nhân",
  },
  properties: {
    description: "Danh sách nhà trọ, phòng và kiểm tra tình trạng phòng qua Rental Service.",
    listTitle: "Nhà trọ",
    roomsTitle: "Danh sách phòng",
    selectProperty: "Chọn một nhà trọ để xem danh sách phòng",
    columns: { code: "Mã phòng", floor: "Tầng", price: "Giá thuê", status: "Trạng thái" },
    status: { available: "Còn trống", occupied: "Đang thuê", maintenance: "Bảo trì" },
    availability: {
      button: "Kiểm tra qua Rental",
      result: (room: string, property: string, available: boolean) =>
        available
          ? `Phòng ${room} (${property}) còn trống, có thể tạo hợp đồng mới.`
          : `Phòng ${room} (${property}) hiện không thể tạo hợp đồng mới.`,
    },
  },
} as const

/** Backend `error.code` -> Vietnamese text. */
export const errorMessages: Record<string, string> = {
  VALIDATION_ERROR: "Dữ liệu không hợp lệ. Vui lòng kiểm tra lại.",
  UNAUTHENTICATED: "Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.",
  ACCESS_DENIED: "Bạn không có quyền thực hiện thao tác này.",
  RESOURCE_NOT_FOUND: "Không tìm thấy dữ liệu yêu cầu.",
  METHOD_NOT_ALLOWED: "Thao tác không được hỗ trợ.",
  CONFLICT: "Thao tác xung đột với trạng thái hiện tại.",
  UNSUPPORTED_MEDIA_TYPE: "Định dạng dữ liệu không được hỗ trợ.",
  INTERNAL_ERROR: "Đã xảy ra lỗi hệ thống. Vui lòng thử lại sau.",
  DOWNSTREAM_UNAVAILABLE: "Dịch vụ tạm thời không khả dụng. Vui lòng thử lại sau.",
  NETWORK_ERROR: "Không thể kết nối tới máy chủ.",
  AUTH_INVALID_CREDENTIALS: "Email hoặc mật khẩu không đúng.",
  AUTH_ACCOUNT_NOT_FOUND: "Không tìm thấy tài khoản với email này.",
  AUTH_PROVIDER_DISABLED: "Phương thức đăng nhập này chưa được bật.",
  PROPERTY_NOT_FOUND: "Không tìm thấy nhà trọ.",
  ROOM_NOT_FOUND: "Không tìm thấy phòng.",
  ROOM_NOT_AVAILABLE: "Phòng hiện không thể tạo hợp đồng mới.",
  CONTRACT_OVERLAP: "Thời gian hợp đồng bị trùng với hợp đồng khác của phòng.",
  METER_READING_DECREASING: "Chỉ số mới không được nhỏ hơn chỉ số cũ.",
  INVOICE_ALREADY_PAID: "Hóa đơn đã được thanh toán.",
  PAYMENT_EXCEEDS_BALANCE: "Số tiền thanh toán vượt quá số dư còn lại.",
}

export function getErrorMessage(error: unknown): string {
  if (isApiError(error)) {
    return errorMessages[error.code] ?? errorMessages.INTERNAL_ERROR
  }
  return errorMessages.INTERNAL_ERROR
}
