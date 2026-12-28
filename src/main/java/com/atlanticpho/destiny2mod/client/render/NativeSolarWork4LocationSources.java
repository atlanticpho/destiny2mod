package com.atlanticpho.destiny2mod.client.render;

/** One source Work4 row. The low nibble is the count, then selectors in consumption order. */
final class NativeSolarWork4LocationSources {
    private NativeSolarWork4LocationSources() {}
    static int require(int sequence,int work,int ordinal) {
        int packed=switch(ordinal){
            case 0 -> switch(sequence){
                case 0x80C3474F -> switch(work){
                    case 0 -> 0x2103;
                    case 1 -> 0x2303;
                    case 3,4,6,7,8,9 -> 0x0011;
                    case 5,11 -> 0x0031;
                    case 13 -> 0x0212;
                    default -> 0;
                };
                case 0x80C35721 -> switch(work){
                    case 2,5,7 -> 0x0212;
                    case 3,6,8 -> 0x0011;
                    case 4 -> 0x0031;
                    default -> 0;
                };
                case 0x80C3576A -> switch(work){
                    case 3 -> 0x0212;
                    case 4 -> 0x0232;
                    case 5,10 -> 0x0412;
                    case 6,7 -> 0x0012;
                    case 8 -> 0x0011;
                    case 9 -> 0x4213;
                    case 11 -> 0x0242;
                    default -> 0;
                };
                case 0x80C333C1 -> switch(work){
                    case 0,1,2 -> 0x0001;
                    case 4,5 -> 0x0021;
                    default -> 0;
                };
                case 0x80C359DC -> switch(work){
                    case 2,3,4,6,7,11,12,13,15 -> 0x0212;
                    case 5 -> 0x2143;
                    case 8 -> 0x0041;
                    case 9,14 -> 0x0242;
                    case 10 -> 0x0252;
                    default -> 0;
                };
                case 0x80C357D6 -> switch(work){
                    case 3,4,5,6,7,8,12,15,17,19,20 -> 0x0322;
                    case 9,16 -> 0x0021;
                    case 14 -> 0x0212;
                    case 18 -> 0x0312;
                    default -> 0;
                };
                case 0x80A5B717 -> switch(work){
                    case 1,4 -> 0x0212;
                    default -> 0;
                };
                case 0x80C3106B -> switch(work){
                    case 1,4 -> 0x0212;
                    default -> 0;
                };
                case 0x80C3109E -> switch(work){
                    case 0,1,2,3 -> 0x0001;
                    case 4,5 -> 0x0011;
                    default -> 0;
                };
                case 0x80C33EC1 -> switch(work){
                    case 0,2 -> 0x0102;
                    case 3,4 -> 0x0001;
                    default -> 0;
                };
                case 0x80C310A7 -> switch(work){
                    case 1,4 -> 0x0212;
                    default -> 0;
                };
                case 0x80C3115E -> switch(work){
                    case 0,2,3,7,8 -> 0x0001;
                    case 5 -> 0x0102;
                    case 6 -> 0x0202;
                    case 11,23 -> 0x0652;
                    case 12,13,14,15,18,24,25,26,27,30 -> 0x0252;
                    case 16,17,28,29 -> 0x0152;
                    default -> 0;
                };
                case 0x80D8D8FC -> switch(work){
                    case 0,3,7,9,10,11,13 -> 0x0102;
                    case 1 -> 0x0122;
                    case 2 -> 0x0031;
                    case 4,5 -> 0x0041;
                    case 6 -> 0x1033;
                    case 8,12 -> 0x0132;
                    default -> 0;
                };
                default -> 0;
            };
            case 1 -> switch(sequence){
                case 0x80C359DC -> switch(work){
                    case 4 -> 0x0232;
                    default -> 0;
                };
                case 0x80C3115E -> switch(work){
                    case 14,26 -> 0x0212;
                    default -> 0;
                };
                default -> 0;
            };
            case 2 -> switch(sequence){
                case 0x80C359DC -> switch(work){
                    case 4 -> 0x0232;
                    default -> 0;
                };
                case 0x80C3115E -> switch(work){
                    case 14,26 -> 0x0212;
                    default -> 0;
                };
                default -> 0;
            };
            default -> 0;
        };
        if(packed==0)throw new IllegalArgumentException("Unowned original Work4 selector array");
        return packed;
    }
}
