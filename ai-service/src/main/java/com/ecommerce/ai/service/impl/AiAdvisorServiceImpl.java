package com.ecommerce.ai.service.impl;

import com.ecommerce.ai.dto.*;
import com.ecommerce.ai.service.AiAdvisorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class AiAdvisorServiceImpl implements AiAdvisorService {

    @Autowired(required = false)
    private ChatModel chatModel;

    @Value("${spring.ai.openai.api-key:demo-api-key}")
    private String apiKey;

    @Override
    public ChatResponse consult(ChatRequest request) {
        SkinType skinType = determineSkinType(request);
        log.info("Beauty AI Consultation invoked. Detected Skin Type: {}, User Message: '{}'", skinType, request.getMessage());

        String aiReply = null;

        // 1. If real Spring AI OpenAI ChatModel is configured with a valid API key, use it
        if (chatModel != null && apiKey != null && !apiKey.trim().isEmpty() && !apiKey.equals("demo-api-key")) {
            try {
                String systemPrompt = "You are a professional Dermatological Skincare & Cosmetic Beauty Specialist. " +
                        "Advise the client based on their skin type (" + skinType + ") and request. " +
                        "Provide a structured AM/PM skincare routine, non-comedogenic makeup and foundation advice, " +
                        "and recommend suitable ingredients (like Niacinamide, Hyaluronic Acid, Snail Mucin, Ceramides). " +
                        "Keep tone encouraging, elegant, and informative.";
                String fullPrompt = systemPrompt + "\nUser question: " + request.getMessage();
                aiReply = chatModel.call(fullPrompt);
            } catch (Exception e) {
                log.warn("Spring AI OpenAI call failed ({}), falling back to internal expert consultation engine.", e.getMessage());
            }
        }

        // 2. Generate curated, clinical recommendation bundle
        return buildConsultationResponse(skinType, request.getMessage(), aiReply);
    }

    @Override
    public ChatResponse getRecommendationsBySkinType(SkinType skinType) {
        return buildConsultationResponse(skinType, "Curated recommendation for " + skinType + " skin", null);
    }

    @Override
    public Map<String, Object> getSkinTypeGuides() {
        Map<String, Object> guides = new LinkedHashMap<>();
        guides.put("OILY", Map.of(
                "title", "Oily & Shine-Prone Skin",
                "characteristics", "Excess sebum, enlarged pores, midday shine, prone to blackheads",
                "keyIngredients", List.of("Niacinamide", "Salicylic Acid (BHA)", "Zinc PCA", "Hyaluronic Acid"),
                "makeupFinish", "Soft-Matte or Oil-Control Powder"
        ));
        guides.put("DRY", Map.of(
                "title", "Dry & Dehydrated Skin",
                "characteristics", "Tightness, flakiness, rough texture, fine lines, dull appearance",
                "keyIngredients", List.of("Hyaluronic Acid", "Ceramides", "Squalane", "Glycerin"),
                "makeupFinish", "Dewy, Luminous Serum Foundation"
        ));
        guides.put("COMBINATION", Map.of(
                "title", "Combination Skin",
                "characteristics", "Oily T-zone (forehead, nose, chin) with normal or dry cheeks",
                "keyIngredients", List.of("Niacinamide", "Centella Asiatica", "Lightweight Hyaluronic Acid"),
                "makeupFinish", "Natural Satin Finish with T-zone setting powder"
        ));
        guides.put("SENSITIVE", Map.of(
                "title", "Sensitive & Reactive Skin",
                "characteristics", "Redness, burning sensation, easily triggered by fragrances or harsh actives",
                "keyIngredients", List.of("Centella Asiatica (Cica)", "Snail Mucin", "Panthenol", "Ceramides"),
                "makeupFinish", "Mineral, Hypoallergenic Breathable Foundation"
        ));
        guides.put("ACNE_PRONE", Map.of(
                "title", "Acne-Prone & Blemish Skin",
                "characteristics", "Active breakouts, clogged pores, inflammation, post-acne marks",
                "keyIngredients", List.of("Zinc", "Niacinamide 10%", "Salicylic Acid", "Tea Tree"),
                "makeupFinish", "Non-comedogenic oil-free foundation"
        ));
        guides.put("NORMAL", Map.of(
                "title", "Balanced / Normal Skin",
                "characteristics", "Well-balanced moisture and sebum, small pores, smooth texture",
                "keyIngredients", List.of("Vitamin C", "Antioxidants", "Peptides", "Broad-Spectrum SPF"),
                "makeupFinish", "Natural or Radiant Finish"
        ));
        return guides;
    }

    private SkinType determineSkinType(ChatRequest request) {
        if (request.getSkinType() != null) {
            return request.getSkinType();
        }

        String msg = (request.getMessage() != null) ? request.getMessage().toLowerCase() : "";
        if (msg.contains("oil") || msg.contains("greasy") || msg.contains("shine")) {
            return SkinType.OILY;
        } else if (msg.contains("dry") || msg.contains("flake") || msg.contains("tight")) {
            return SkinType.DRY;
        } else if (msg.contains("acne") || msg.contains("pimple") || msg.contains("blemish") || msg.contains("breakout")) {
            return SkinType.ACNE_PRONE;
        } else if (msg.contains("sensitive") || msg.contains("red") || msg.contains("burn") || msg.contains("irritat")) {
            return SkinType.SENSITIVE;
        } else if (msg.contains("combo") || msg.contains("combination") || msg.contains("t-zone")) {
            return SkinType.COMBINATION;
        }
        return SkinType.OILY; // Default tailored to most common request
    }

    private ChatResponse buildConsultationResponse(SkinType skinType, String userQuery, String customAiReply) {
        List<RecommendedProductDto> products = new ArrayList<>();
        List<String> amRoutine = new ArrayList<>();
        List<String> pmRoutine = new ArrayList<>();
        List<String> makeupTips = new ArrayList<>();
        List<String> lifestyleTips = new ArrayList<>();
        String responseText = customAiReply;

        switch (skinType) {
            case OILY:
            case ACNE_PRONE:
                if (responseText == null) {
                    responseText = "✨ **Hello! I'm your AI Beauty & Skincare Specialist.**\n\n" +
                            "For **Oily & Acne-Prone Skin**, your primary goals are **sebum regulation, pore decongestion, and shine-free makeup wear** without dehydrating your moisture barrier.\n\n" +
                            "Here is your personalized Skincare Protocol and Makeup Recommendations:";
                }
                amRoutine = List.of(
                        "1. Cleanse with a gentle Purifying Gel containing Zinc PCA",
                        "2. Treat with Niacinamide 10% + Zinc 1% serum to minimize pores & control oil",
                        "3. Moisturize with an oil-free water gel (Hyaluronic Acid based)",
                        "4. Finish with an ultra-light matte broad-spectrum SPF 50+"
                );
                pmRoutine = List.of(
                        "1. Double Cleanse with Micellar Water followed by Foaming Cleanser",
                        "2. Apply Niacinamide or gentle BHA exfoliant (2-3 times/week)",
                        "3. Lock in lightweight hydration with a non-comedogenic barrier gel"
                );
                makeupTips = List.of(
                        "💄 **Primer:** Use an oil-free mattifying primer on your T-zone.",
                        "💄 **Foundation:** Choose a soft-matte longwear formula (like Fenty Pro Filt'r) that won't oxidize.",
                        "💄 **Setting:** Press (don't swipe) translucent setting powder into oily zones with a velvet puff."
                );
                lifestyleTips = List.of(
                        "Always blot excess oil with blotting papers instead of piling on powder.",
                        "Clean your makeup brushes weekly to prevent bacterial breakouts."
                );

                // Add real products from catalog
                products.add(RecommendedProductDto.builder()
                        .id(2L)
                        .name("La Roche-Posay Effaclar Purifying Foaming Gel")
                        .description("Purifying daily face wash for Oily & Acne-Prone skin with Zinc PCA.")
                        .price(new BigDecimal("19.99"))
                        .imageUrl("https://images.unsplash.com/photo-1571781926291-c477ebfd024b")
                        .category("Cleanser")
                        .whyRecommended("Cleanses excess oil and reduces acne-causing bacteria without drying skin.")
                        .applicationStep("Step 1 (AM & PM Cleanser)")
                        .build());

                products.add(RecommendedProductDto.builder()
                        .id(3L)
                        .name("The Ordinary Niacinamide 10% + Zinc 1%")
                        .description("High-strength vitamin and mineral blemish formula for oil control.")
                        .price(new BigDecimal("10.50"))
                        .imageUrl("https://images.unsplash.com/photo-1620916566398-39f1143ab7be")
                        .category("Serum")
                        .whyRecommended("Clinically proven to balance sebum activity and visibly tighten enlarged pores.")
                        .applicationStep("Step 2 (Active Serum)")
                        .build());

                products.add(RecommendedProductDto.builder()
                        .id(6L)
                        .name("Fenty Beauty Pro Filt'r Soft Matte Longwear Foundation")
                        .description("Award-winning climate-adaptive oil-free matte foundation.")
                        .price(new BigDecimal("40.00"))
                        .imageUrl("https://images.unsplash.com/photo-1522337360788-8b13dee7a37e")
                        .category("Makeup")
                        .whyRecommended("Gives smooth, shine-free coverage that resists sweat and humidity all day.")
                        .applicationStep("Makeup Step (Foundation)")
                        .build());

                products.add(RecommendedProductDto.builder()
                        .id(8L)
                        .name("Laura Mercier Translucent Loose Setting Powder")
                        .description("Cult-favorite setting powder with 16-hour shine control.")
                        .price(new BigDecimal("44.00"))
                        .imageUrl("https://images.unsplash.com/photo-1516975080664-ed2fc6a32937")
                        .category("Makeup")
                        .whyRecommended("Sets makeup flawlessly without caking or white cast, absorbing oil for 16h.")
                        .applicationStep("Makeup Step (Finishing)")
                        .build());
                break;

            case DRY:
                if (responseText == null) {
                    responseText = "✨ **Hello! I'm your AI Beauty & Skincare Specialist.**\n\n" +
                            "For **Dry & Dehydrated Skin**, your top priorities are **replenishing lost ceramides, deep humectant hydration, and dewy radiant makeup** that never clings to dry patches.\n\n" +
                            "Here is your customized Hydration & Makeup Routine:";
                }
                amRoutine = List.of(
                        "1. Cleanse with a non-foaming Hydrating Cleanser rich in Ceramides & Hyaluronic Acid",
                        "2. Mist face and pat in Snail Mucin 96 Essence while skin is damp",
                        "3. Apply an intensive barrier cream with Squalane or Shea Butter",
                        "4. Finish with a nourishing dewy-finish Sunscreen SPF 50+"
                );
                pmRoutine = List.of(
                        "1. Gentle Cleansing Balm / Oil followed by Hydrating Cleanser",
                        "2. Layer Snail Mucin or Hyaluronic Acid serum",
                        "3. Seal with a rich overnight barrier recovery moisturizer"
                );
                makeupTips = List.of(
                        "💄 **Skin Prep:** Let your moisturizer sit for 3 minutes before makeup.",
                        "💄 **Foundation:** Opt for a serum-infused dewy foundation (like Rare Beauty Liquid Touch).",
                        "💄 **Avoid:** Heavy matte powders. Use a hydrating setting spray instead."
                );
                lifestyleTips = List.of(
                        "Drink 2-3 liters of water and use a room humidifier while sleeping.",
                        "Avoid washing face with hot water which strips natural protective lipids."
                );

                products.add(RecommendedProductDto.builder()
                        .id(1L)
                        .name("CeraVe Hydrating Facial Cleanser")
                        .description("Formulated with 3 Essential Ceramides & Hyaluronic Acid.")
                        .price(new BigDecimal("15.99"))
                        .imageUrl("https://images.unsplash.com/photo-1556228720-195a672e8a03")
                        .category("Cleanser")
                        .whyRecommended("Restores moisture balance and preserves your skin's protective moisture barrier.")
                        .applicationStep("Step 1 (AM & PM Cleanser)")
                        .build());

                products.add(RecommendedProductDto.builder()
                        .id(4L)
                        .name("COSRX Advanced Snail 96 Mucin Power Essence")
                        .description("96% Snail Secretion Filtrate for intense hydration and glass-skin glow.")
                        .price(new BigDecimal("18.00"))
                        .imageUrl("https://images.unsplash.com/photo-1608248597359-07b1a8f6d892")
                        .category("Essence")
                        .whyRecommended("Delivers deep hydration, heals dry patches, and gives a radiant plump glow.")
                        .applicationStep("Step 2 (Hydrating Essence)")
                        .build());

                products.add(RecommendedProductDto.builder()
                        .id(7L)
                        .name("Rare Beauty Liquid Touch Weightless Foundation")
                        .description("Serum-like, breathable foundation with radiant natural finish.")
                        .price(new BigDecimal("30.00"))
                        .imageUrl("https://images.unsplash.com/photo-1512496015851-a90fb38ba796")
                        .category("Makeup")
                        .whyRecommended("Weightless formula glides over dry skin without clinging to dry spots.")
                        .applicationStep("Makeup Step (Dewy Foundation)")
                        .build());
                break;

            case COMBINATION:
            case SENSITIVE:
            case NORMAL:
            default:
                if (responseText == null) {
                    responseText = "✨ **Hello! I'm your AI Beauty & Skincare Specialist.**\n\n" +
                            "For **" + skinType + " Skin**, balance is key! We focus on **calming soothing actives, weightless hydration, and flexible natural-finish makeup**.\n\n" +
                            "Here is your personalized routine:";
                }
                amRoutine = List.of(
                        "1. Wash with a gentle pH-balanced Hydrating Cleanser",
                        "2. Apply Snail Mucin 96 Essence to calm and plump the skin",
                        "3. Target T-zone with Niacinamide serum if oil-prone",
                        "4. Protect with a soothing non-greasy sunscreen"
                );
                pmRoutine = List.of(
                        "1. Gentle evening cleanse with warm water",
                        "2. Layer calming essence followed by lightweight hydro-boost gel",
                        "3. Target specific concerns with spot treatments as needed"
                );
                makeupTips = List.of(
                        "💄 **Technique:** Multi-prime: use mattifying primer on T-zone and hydrating primer on cheeks.",
                        "💄 **Foundation:** Natural satin finish foundation that adjusts to both dry and oily zones.",
                        "💄 **Setting:** Light dusting of translucent powder exclusively on the center of the face."
                );
                lifestyleTips = List.of(
                        "Patch-test new active ingredients behind your ear before full application.",
                        "Use clean silk or satin pillowcases to prevent micro-irritations."
                );

                products.add(RecommendedProductDto.builder()
                        .id(4L)
                        .name("COSRX Advanced Snail 96 Mucin Power Essence")
                        .description("96% Snail Secretion Filtrate for soothing irritation and glass skin.")
                        .price(new BigDecimal("18.00"))
                        .imageUrl("https://images.unsplash.com/photo-1608248597359-07b1a8f6d892")
                        .category("Essence")
                        .whyRecommended("Universal soother that strengthens sensitive barriers and balances moisture.")
                        .applicationStep("Step 2 (Hydrating Essence)")
                        .build());

                products.add(RecommendedProductDto.builder()
                        .id(5L)
                        .name("Neutrogena Hydro Boost Water Gel Moisturizer")
                        .description("Oil-free, non-comedogenic water gel with Hyaluronic Acid.")
                        .price(new BigDecimal("22.50"))
                        .imageUrl("https://images.unsplash.com/photo-1567928815116-2c96c4217112")
                        .category("Moisturizer")
                        .whyRecommended("Provides intense water hydration without feeling heavy or causing oiliness.")
                        .applicationStep("Step 3 (Daily Moisturizer)")
                        .build());

                products.add(RecommendedProductDto.builder()
                        .id(7L)
                        .name("Rare Beauty Liquid Touch Weightless Foundation")
                        .description("Lightweight buildable foundation with natural finish.")
                        .price(new BigDecimal("30.00"))
                        .imageUrl("https://images.unsplash.com/photo-1512496015851-a90fb38ba796")
                        .category("Makeup")
                        .whyRecommended("Adapts naturally across both dry and oily areas of combination skin.")
                        .applicationStep("Makeup Step (Foundation)")
                        .build());
                break;
        }

        RoutineGuide guide = RoutineGuide.builder()
                .morningRoutine(amRoutine)
                .eveningRoutine(pmRoutine)
                .makeupTips(makeupTips)
                .build();

        return ChatResponse.builder()
                .reply(responseText)
                .detectedSkinType(skinType)
                .routineGuide(guide)
                .recommendedProducts(products)
                .lifestyleTips(lifestyleTips)
                .build();
    }
}
